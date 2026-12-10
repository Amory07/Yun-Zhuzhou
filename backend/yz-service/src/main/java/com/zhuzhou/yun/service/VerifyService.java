package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhuzhou.yun.common.*;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.enums.BizEnums;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class VerifyService {
    private final ZzOrderMapper orderMapper;
    private final ZzVerifyRecordMapper verifyMapper;
    private final SysUserMapper userMapper;
    private final ZzPointRecordMapper pointMapper;
    private final ZzMessageMapper messageMapper;
    private final ZzMemberLevelMapper levelMapper;
    private final OrderService orderService;
    private final StringRedisTemplate redis;

    @Transactional
    public Map<String, Object> scan(Dtos.VerifyRequest req) {
        // 允许任意输入：空核销码按空串处理，走"核销码不存在"业务分支，不产生 500
        req.setQrCode(req.getQrCode() == null ? "" : req.getQrCode());
        String key = req.getIdempotencyKey();
        String ck = key == null || key.trim().isEmpty() ? null : AppConstants.REDIS_IDEMPOTENCY + "verify:" + key;
        if (ck != null) {
            String cached = redis.opsForValue().get(ck);
            if (cached != null) return Map.of("success", true, "cached", true);
            if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(ck + ":lock", "1", 30, TimeUnit.SECONDS))) {
                throw new BizException(ErrorCode.DUPLICATE_REQUEST);
            }
        }
        try {
            ZzOrder order = orderMapper.selectOne(Wrappers.<ZzOrder>lambdaQuery().eq(ZzOrder::getQrCode, req.getQrCode()));
            if (order == null) {
                record(null, req, 0, "核销码不存在");
                throw new BizException(ErrorCode.PARAM_INVALID, "核销码不存在");
            }
            if (order.getStatus() == 2 || order.getStatus() == 3) {
                record(order, req, 0, "核销码已使用");
                throw new BizException(ErrorCode.QR_USED);
            }
            if (order.getStatus() != 1) {
                record(order, req, 0, "订单状态不允许核销");
                throw new BizException(ErrorCode.STATUS_NOT_ALLOWED);
            }
            if (CurrentUser.type() == 2 && !order.getMerchantId().equals(CurrentUser.id())) {
                record(order, req, 0, "跨景区核销");
                throw new BizException(ErrorCode.NO_PERMISSION);
            }
            if (!order.getVisitDate().equals(LocalDate.now())) {
                record(order, req, 0, "非入园日期核销");
                throw new BizException(ErrorCode.QR_EXPIRED);
            }

            orderService.changeStatus(order, BizEnums.OrderStatus.VERIFIED, null);
            order.setVerifyTime(LocalDateTime.now());
            orderMapper.updateById(order);
            record(order, req, 1, null);

            int points = order.getPayAmount() == null ? 0 : order.getPayAmount().intValue();
            if (points > 0) {
                SysUser user = userMapper.selectById(order.getUserId());
                int balance = (user.getPointBalance() == null ? 0 : user.getPointBalance()) + points;
                user.setPointBalance(balance);
                int level = levelMapper.selectList(Wrappers.<ZzMemberLevel>lambdaQuery()
                                .le(ZzMemberLevel::getMinPoints, balance).orderByDesc(ZzMemberLevel::getLevel))
                        .stream().findFirst().map(ZzMemberLevel::getLevel).orElse(1);
                user.setMemberLevel(level);
                userMapper.updateById(user);
                pointMapper.insert(ZzPointRecord.builder().userId(user.getId()).changeType(1).points(points)
                        .balance(balance).bizType("verify").bizId(order.getId()).remark("核销完成获得积分").build());
            }
            messageMapper.insert(ZzMessage.builder().userId(order.getUserId()).msgType("verify")
                    .title("核销成功").content("订单 " + order.getOrderNo() + " 已核销入园，积分已入账。").build());

            Map<String, Object> result = Map.of("success", true, "orderNo", order.getOrderNo(),
                    "visitorName", CryptoUtil.mask(order.getVisitorName(), false), "points", points);
            if (ck != null) redis.opsForValue().set(ck, "ok", 24, TimeUnit.HOURS);
            return result;
        } finally {
            if (ck != null) redis.delete(ck + ":lock");
        }
    }

    private void record(ZzOrder order, Dtos.VerifyRequest req, int result, String failReason) {
        verifyMapper.insert(ZzVerifyRecord.builder()
                .orderId(order == null ? 0L : order.getId())
                .qrCode(req.getQrCode())
                .verifyUserId(CurrentUser.id())
                .verifyType(req.getVerifyType() == null ? 1 : req.getVerifyType())
                .deviceNo(req.getDeviceNo())
                .result(result)
                .failReason(failReason)
                .build());
    }

    public List<ZzVerifyRecord> records(Long orderId) {
        return verifyMapper.selectList(Wrappers.<ZzVerifyRecord>lambdaQuery()
                .eq(orderId != null, ZzVerifyRecord::getOrderId, orderId)
                .orderByDesc(ZzVerifyRecord::getCreateTime));
    }
}
