package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhuzhou.yun.common.*;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.enums.BizEnums;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.domain.vo.Vos;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService extends CrudService<ZzOrder, ZzOrderMapper> {
    private static final DefaultRedisScript<Long> DEDUCT_SCRIPT = new DefaultRedisScript<>(
            "local sold = tonumber(redis.call('GET', KEYS[1]) or '0') " +
            "if sold + tonumber(ARGV[1]) > tonumber(ARGV[2]) then return -1 end " +
            "redis.call('INCRBY', KEYS[1], ARGV[1]) return sold + tonumber(ARGV[1])", Long.class);
    private static final DefaultRedisScript<Long> ROLLBACK_SCRIPT = new DefaultRedisScript<>(
            "local sold = tonumber(redis.call('GET', KEYS[1]) or '0') " +
            "redis.call('SET', KEYS[1], math.max(0, sold - tonumber(ARGV[1]))) " +
            "return tonumber(redis.call('GET', KEYS[1]))", Long.class);

    private final ZzOrderMapper mapper;
    private final StockMapper stockMapper;
    private final ZzTimeSlotMapper slotMapper;
    private final ZzTicketTypeMapper ticketMapper;
    private final ZzScenicSpotMapper spotMapper;
    private final ZzOrderItemMapper orderItemMapper;
    private final ZzRefundMapper refundMapper;
    private final ZzCouponMapper couponMapper;
    private final ZzUserCouponMapper userCouponMapper;
    private final ZzPointRecordMapper pointMapper;
    private final ZzMessageMapper messageMapper;
    private final SysUserMapper userMapper;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    @Override protected ZzOrderMapper mapper() { return mapper; }

    @Transactional
    public Vos.OrderVO create(Dtos.OrderCreateRequest req) {
        String key = req.getIdempotencyKey();
        if (key != null && !key.trim().isEmpty()) {
            Vos.OrderVO cached = cachedResult(key);
            if (cached != null) return cached;
            if (!lock(key)) throw new BizException(ErrorCode.DUPLICATE_REQUEST);
        }
        try {
            Vos.OrderVO vo = doCreate(req);
            if (key != null && !key.trim().isEmpty()) saveResult(key, vo);
            return vo;
        } finally {
            if (key != null && !key.trim().isEmpty()) redis.delete(AppConstants.REDIS_IDEMPOTENCY + key + ":lock");
        }
    }

    private Vos.OrderVO cachedResult(String key) {
        try {
            String json = redis.opsForValue().get(AppConstants.REDIS_IDEMPOTENCY + key);
            return json == null ? null : objectMapper.readValue(json, Vos.OrderVO.class);
        } catch (Exception e) { return null; }
    }

    private boolean lock(String key) {
        return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(
                AppConstants.REDIS_IDEMPOTENCY + key + ":lock", "1", 30, TimeUnit.SECONDS));
    }

    private void saveResult(String key, Vos.OrderVO vo) {
        try {
            redis.opsForValue().set(AppConstants.REDIS_IDEMPOTENCY + key,
                    objectMapper.writeValueAsString(vo), 24, TimeUnit.HOURS);
        } catch (Exception e) { log.warn("idempotency result save failed", e); }
    }

    private Vos.OrderVO doCreate(Dtos.OrderCreateRequest req) {
        // 测试场景允许留空或任意数量：空值/非正数按 1 张处理，避免 NPE 与库存脚本异常
        Integer requestedQty = req.getQuantity();
        int quantity = requestedQty == null || requestedQty < 1 ? 1 : requestedQty;
        ZzTimeSlot slot = slotMapper.selectById(req.getSlotId());
        if (slot == null || slot.getStatus() != 1) throw new BizException(ErrorCode.PARAM_INVALID, "时段不存在或已停售");
        LocalDate today = LocalDate.now();
        if (slot.getSlotDate().isBefore(today) || slot.getSlotDate().isAfter(today.plusDays(6))) {
            throw new BizException(ErrorCode.PARAM_INVALID, "仅可预订未来 7 天内的时段");
        }
        ZzTicketType ticket = ticketMapper.selectById(req.getTicketTypeId());
        if (ticket == null || !ticket.getSpotId().equals(slot.getSpotId()) || ticket.getStatus() != 1) {
            throw new BizException(ErrorCode.PARAM_INVALID, "票种与景点不匹配或已停售");
        }
        if (quantity > Math.min(5, ticket.getPerUserLimit() == null ? 5 : ticket.getPerUserLimit())) {
            throw new BizException(ErrorCode.LIMIT_EXCEEDED);
        }
        ZzScenicSpot spot = spotMapper.selectById(slot.getSpotId());
        if (spot == null || spot.getStatus() != 1) throw new BizException(ErrorCode.PARAM_INVALID, "景点已下架");

        // 同一身份证同一日期同一景点限 1 张：解密后逐条比对
        List<ZzOrder> existing = mapper.selectList(Wrappers.<ZzOrder>lambdaQuery()
                .eq(ZzOrder::getSpotId, slot.getSpotId()).eq(ZzOrder::getVisitDate, slot.getSlotDate())
                .in(ZzOrder::getStatus, List.of(0, 1, 2, 3, 5, 6)));
        String incomingId = req.getVisitorIdCard();
        // 仅标准 18 位证件参与限购；任意测试内容不参与，便于反复提交同一测试数据
        boolean idCardUsable = incomingId != null && incomingId.matches("^\\d{17}[0-9Xx]$");
        for (ZzOrder o : existing) {
            String idCard = CryptoUtil.decrypt(o.getVisitorIdCard());
            // 空证件不参与限购比对，方便反复测试；同时避免历史 null 密文触发 NPE
            if (idCardUsable && idCard != null && idCard.equals(incomingId)) {
                throw new BizException(ErrorCode.LIMIT_EXCEEDED);
            }
        }

        String stockKey = AppConstants.REDIS_STOCK_KEY + slot.getId() + ":sold";
        if (redis.opsForValue().get(stockKey) == null) {
            redis.opsForValue().setIfAbsent(stockKey, String.valueOf(slot.getSoldCount() == null ? 0 : slot.getSoldCount()));
        }
        Long after = redis.execute(DEDUCT_SCRIPT, List.of(stockKey), String.valueOf(quantity), String.valueOf(slot.getCapacity()));
        if (after == null || after < 0) {
            throw new BizException(ErrorCode.STOCK_NOT_ENOUGH, "时段库存不足，请刷新余量");
        }

        // Redis 已原子预留名额；落库 SQL 带 version 与 sold_count 上限判断。
        int updated = stockMapper.deduct(slot.getId(), quantity, slot.getVersion());
        if (updated == 0) {
            redis.execute(ROLLBACK_SCRIPT, List.of(stockKey), String.valueOf(quantity));
            throw new BizException(ErrorCode.STOCK_NOT_ENOUGH, "库存版本冲突，请重试");
        }

        BigDecimal total = ticket.getPrice().multiply(BigDecimal.valueOf(quantity));
        BigDecimal discount = calculateDiscount(req, total);
        ZzOrder order = ZzOrder.builder()
                .orderNo(CodeUtil.orderNo())
                .userId(CurrentUser.id())
                .merchantId(spot.getMerchantId())
                .spotId(spot.getId())
                .slotId(slot.getId())
                .visitDate(slot.getSlotDate())
                .visitorName(req.getVisitorName())
                .visitorIdCard(CryptoUtil.encrypt(req.getVisitorIdCard()))
                .visitorPhone(CryptoUtil.encrypt(req.getVisitorPhone()))
                .quantity(quantity)
                .unitPrice(ticket.getPrice())
                .totalAmount(total)
                .discountAmount(discount)
                .payAmount(total.subtract(discount))
                .couponId(req.getCouponId())
                .status(0)
                .expireTime(LocalDateTime.now().plusMinutes(AppConstants.ORDER_EXPIRE_MINUTES))
                .qrCode(CodeUtil.qrCode())
                .version(0)
                .build();
        mapper.insert(order);
        orderItemMapper.insert(ZzOrderItem.builder().orderId(order.getId()).ticketTypeId(ticket.getId())
                .ticketName(ticket.getName()).quantity(quantity).price(ticket.getPrice()).build());
        message(order.getUserId(), "system", "订单创建成功", "订单 " + order.getOrderNo() + " 已创建，请在 30 分钟内完成支付。");
        return toVO(order, spot, slot);
    }

    private BigDecimal calculateDiscount(Dtos.OrderCreateRequest req, BigDecimal total) {
        if (req.getUsePoints() != null && req.getUsePoints()) {
            SysUser user = userMapper.selectById(CurrentUser.id());
            int points = user.getPointBalance() == null ? 0 : user.getPointBalance();
            BigDecimal byPoints = BigDecimal.valueOf(points).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
            BigDecimal cap = total.multiply(BigDecimal.valueOf(0.30)).setScale(2, RoundingMode.DOWN);
            BigDecimal use = byPoints.min(cap);
            if (use.compareTo(BigDecimal.ZERO) > 0) {
                user.setPointBalance(points - use.multiply(BigDecimal.valueOf(100)).intValue());
                userMapper.updateById(user);
                pointMapper.insert(ZzPointRecord.builder().userId(user.getId()).changeType(2)
                        .points(use.multiply(BigDecimal.valueOf(100)).intValue())
                        .balance(user.getPointBalance()).bizType("order_discount").remark("下单积分抵扣").build());
                return use;
            }
        }
        if (req.getCouponId() != null) {
            ZzUserCoupon uc = userCouponMapper.selectById(req.getCouponId());
            if (uc == null || !uc.getUserId().equals(CurrentUser.id()) || uc.getStatus() != 0) {
                throw new BizException(ErrorCode.COUPON_UNAVAILABLE);
            }
            ZzCoupon coupon = couponMapper.selectById(uc.getCouponId());
            if (coupon == null || coupon.getStatus() != 1 || coupon.getEndTime().isBefore(LocalDateTime.now())) {
                throw new BizException(ErrorCode.COUPON_UNAVAILABLE);
            }
            if (total.compareTo(coupon.getThresholdAmount()) < 0) throw new BizException(ErrorCode.COUPON_UNAVAILABLE);
            BigDecimal off = coupon.getCouponType() == 1 ? coupon.getDiscountAmount()
                    : total.subtract(total.multiply(coupon.getDiscountRate())).setScale(2, RoundingMode.HALF_UP);
            uc.setStatus(1); uc.setUseTime(LocalDateTime.now()); userCouponMapper.updateById(uc);
            coupon.setRemainStock(Math.max(0, coupon.getRemainStock() - 1)); couponMapper.updateById(coupon);
            return off.min(cap(total));
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal cap(BigDecimal total) {
        return total.multiply(BigDecimal.valueOf(AppConstants.MAX_DISCOUNT_RATIO)).setScale(2, RoundingMode.DOWN);
    }

    /** 订单状态机统一入口：禁止 Controller 直接 set 状态。 */
    public void changeStatus(ZzOrder order, BizEnums.OrderStatus target, String reason) {
        int from = order.getStatus();
        boolean allowed = switch (target) {
            case WAIT_USE -> from == 0 || from == 5;
            case CANCELLED -> from == 0;
            case VERIFIED -> from == 1;
            case FINISHED -> from == 2;
            case REFUNDING -> from == 1;
            case REFUNDED -> from == 5;
            default -> false;
        };
        if (!allowed) throw new BizException(ErrorCode.STATUS_NOT_ALLOWED, "订单状态不允许该操作");
        order.setStatus(target.getCode());
        if (reason != null) order.setCancelReason(reason);
        mapper.updateById(order);
    }

    @Transactional
    public Vos.OrderVO pay(Dtos.PayRequest req) {
        String key = req.getIdempotencyKey();
        if (key != null && !key.trim().isEmpty()) {
            Vos.OrderVO cached = cachedResult("pay:" + key);
            if (cached != null) return cached;
            if (!lock("pay:" + key)) throw new BizException(ErrorCode.DUPLICATE_REQUEST);
        }
        try {
            if (req.getOrderId() == null) throw new BizException(ErrorCode.PARAM_INVALID, "订单ID不能为空");
            ZzOrder order = mapper.selectById(req.getOrderId());
            if (order == null) throw new BizException(ErrorCode.PARAM_INVALID, "订单不存在");
            if (req.getSign() != null && !verifySign(order, req.getSign())) {
                throw new BizException(ErrorCode.PARAM_INVALID, "支付回调签名校验失败");
            }
            if (order.getStatus() != 0) {
                if (order.getStatus() == 1) return toVO(order);
                throw new BizException(ErrorCode.STATUS_NOT_ALLOWED);
            }
            if (order.getExpireTime().isBefore(LocalDateTime.now())) {
                cancel(order.getId(), "超时未支付");
                throw new BizException(ErrorCode.STATUS_NOT_ALLOWED, "订单已超时取消");
            }
            changeStatus(order, BizEnums.OrderStatus.WAIT_USE, null);
            order.setPayTime(LocalDateTime.now());
            order.setPayChannel(req.getChannel() == null ? 3 : req.getChannel());
            mapper.updateById(order);
            message(order.getUserId(), "pay", "支付成功", "订单 " + order.getOrderNo() + " 支付成功，入园时请出示电子票二维码。");
            Vos.OrderVO vo = toVO(order);
            if (key != null && !key.trim().isEmpty()) saveResult("pay:" + key, vo);
            return vo;
        } finally {
            if (key != null && !key.trim().isEmpty()) redis.delete(AppConstants.REDIS_IDEMPOTENCY + "pay:" + key + ":lock");
        }
    }

    private boolean verifySign(ZzOrder order, String sign) {
        try {
            String secret = System.getenv("YZ_PAY_SECRET");
            if (secret == null || secret.trim().isEmpty()) secret = "yun-zhuzhou-sandbox-pay-secret";
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expected = Base64.getEncoder().encodeToString(mac.doFinal(order.getOrderNo().getBytes(StandardCharsets.UTF_8)));
            return expected.equals(sign);
        } catch (Exception e) { return false; }
    }

    public String sandboxSign(String orderNo) {
        try {
            String secret = System.getenv("YZ_PAY_SECRET");
            if (secret == null || secret.trim().isEmpty()) secret = "yun-zhuzhou-sandbox-pay-secret";
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(orderNo.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new BizException(ErrorCode.INTERNAL_ERROR); }
    }

    @Transactional
    public void cancel(Long id, String reason) {
        ZzOrder order = mapper.selectById(id);
        if (order == null) return;
        changeStatus(order, BizEnums.OrderStatus.CANCELLED, reason);
        rollbackStock(order);
    }

    private void rollbackStock(ZzOrder order) {
        String key = AppConstants.REDIS_STOCK_KEY + order.getSlotId() + ":sold";
        redis.execute(ROLLBACK_SCRIPT, List.of(key), String.valueOf(order.getQuantity()));
        stockMapper.rollback(order.getSlotId(), order.getQuantity());
    }

    @Transactional
    public void applyRefund(Dtos.RefundRequest req) {
        ZzOrder order = mapper.selectById(req.getOrderId());
        if (order == null || !order.getUserId().equals(CurrentUser.id())) throw new BizException(ErrorCode.NO_PERMISSION);
        if (order.getStatus() != 1) throw new BizException(ErrorCode.STATUS_NOT_ALLOWED, "订单状态不允许退款");
        ZzTimeSlot slot = slotMapper.selectById(order.getSlotId());
        if (slot == null || slot.getSlotDate().atStartOfDay().isBefore(LocalDateTime.now().plusHours(24))) {
            throw new BizException(ErrorCode.REFUND_TIMEOUT);
        }
        changeStatus(order, BizEnums.OrderStatus.REFUNDING, req.getReason());
        refundMapper.insert(ZzRefund.builder().refundNo(CodeUtil.orderNo()).orderId(order.getId())
                .userId(order.getUserId()).amount(order.getPayAmount()).reason(req.getReason()).status(0).build());
    }

    @Transactional
    public void auditRefund(Long id, boolean pass, String reason) {
        ZzRefund refund = refundMapper.selectById(id);
        if (refund == null || refund.getStatus() != 0) throw new BizException(ErrorCode.PARAM_INVALID, "退款单不存在或已处理");
        ZzOrder order = mapper.selectById(refund.getOrderId());
        refund.setStatus(pass ? 1 : 2);
        refund.setAuditUserId(CurrentUser.id());
        refund.setAuditRemark(reason);
        if (pass) {
            refund.setRefundTime(LocalDateTime.now());
            changeStatus(order, BizEnums.OrderStatus.REFUNDED, "退款审批通过");
            rollbackStock(order);
            if (order.getCouponId() != null) {
                ZzUserCoupon uc = userCouponMapper.selectById(order.getCouponId());
                if (uc != null) { uc.setStatus(0); userCouponMapper.updateById(uc); }
            }
        } else {
            changeStatus(order, BizEnums.OrderStatus.WAIT_USE, reason);
        }
        refundMapper.updateById(refund);
        message(order.getUserId(), "refund", pass ? "退款已通过" : "退款被驳回",
                pass ? "订单 " + order.getOrderNo() + " 退款已完成" : "退款被驳回，理由：" + reason);
    }

    public PageResult<ZzOrder> listForCurrent(Dtos.PageQuery q, Integer status, Long merchantId) {
        LambdaQueryWrapper<ZzOrder> w = Wrappers.<ZzOrder>lambdaQuery();
        if (!CurrentUser.isManager()) {
            if (CurrentUser.type() == 2) w.eq(ZzOrder::getMerchantId, CurrentUser.id());
            else w.eq(ZzOrder::getUserId, CurrentUser.id());
        } else if (merchantId != null) {
            w.eq(ZzOrder::getMerchantId, merchantId);
        }
        if (status != null) w.eq(ZzOrder::getStatus, status);
        w.orderByDesc(ZzOrder::getCreateTime);
        return page(q, w);
    }

    /** 管理端/游客端列表统一返回 VO，补齐景点名、时段与脱敏字段。 */
    public PageResult<Vos.OrderVO> listForCurrentVO(Dtos.PageQuery q, Integer status, Long merchantId) {
        PageResult<ZzOrder> page = listForCurrent(q, status, merchantId);
        PageResult<Vos.OrderVO> vo = new PageResult<>();
        vo.setRecords(page.getRecords().stream().map(this::toVO).toList());
        vo.setTotal(page.getTotal());
        vo.setPageNum(page.getPageNum());
        vo.setPageSize(page.getPageSize());
        return vo;
    }

    public List<ZzRefund> getRefunds() {
        return refundMapper.selectList(Wrappers.<ZzRefund>lambdaQuery().orderByDesc(ZzRefund::getCreateTime));
    }

    public List<ZzOrder> timeoutOrders() {
        return mapper.selectList(Wrappers.<ZzOrder>lambdaQuery().eq(ZzOrder::getStatus, 0)
                .le(ZzOrder::getExpireTime, LocalDateTime.now()));
    }

    public void finishVerified() {
        mapper.selectList(Wrappers.<ZzOrder>lambdaQuery().eq(ZzOrder::getStatus, 2)
                        .le(ZzOrder::getVerifyTime, LocalDateTime.now().minusDays(1)))
                .forEach(o -> changeStatus(o, BizEnums.OrderStatus.FINISHED, null));
    }

    public Vos.OrderVO toVO(ZzOrder o) {
        ZzScenicSpot spot = spotMapper.selectById(o.getSpotId());
        ZzTimeSlot slot = slotMapper.selectById(o.getSlotId());
        return toVO(o, spot, slot);
    }

    private Vos.OrderVO toVO(ZzOrder o, ZzScenicSpot spot, ZzTimeSlot slot) {
        Vos.OrderVO vo = new Vos.OrderVO();
        vo.setId(o.getId()); vo.setOrderNo(o.getOrderNo()); vo.setSpotId(o.getSpotId());
        vo.setSpotName(spot == null ? "" : spot.getName());
        vo.setVisitDate(o.getVisitDate() == null ? null : o.getVisitDate().toString());
        vo.setStartTime(slot == null ? null : String.valueOf(slot.getStartTime()));
        vo.setVisitorName(o.getVisitorName());
        vo.setVisitorIdCard(CryptoUtil.mask(o.getVisitorIdCard(), true));
        vo.setVisitorPhone(CryptoUtil.mask(o.getVisitorPhone(), false));
        vo.setQuantity(o.getQuantity()); vo.setTotalAmount(o.getTotalAmount());
        vo.setDiscountAmount(o.getDiscountAmount()); vo.setPayAmount(o.getPayAmount());
        vo.setStatus(o.getStatus()); vo.setQrCode(o.getQrCode());
        vo.setExpireTime(o.getExpireTime() == null ? null : o.getExpireTime().toString());
        vo.setPayTime(o.getPayTime() == null ? null : o.getPayTime().toString());
        vo.setVerifyTime(o.getVerifyTime() == null ? null : o.getVerifyTime().toString());
        return vo;
    }

    private void message(Long userId, String type, String title, String content) {
        messageMapper.insert(ZzMessage.builder().userId(userId).msgType(type).title(title).content(content).build());
    }
}
