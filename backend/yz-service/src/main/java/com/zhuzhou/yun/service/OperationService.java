package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhuzhou.yun.common.*;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OperationService {
    private final ZzMerchantMapper merchantMapper;
    private final ZzScenicSpotMapper spotMapper;
    private final ZzTicketTypeMapper ticketMapper;
    private final ZzTimeSlotMapper slotMapper;
    private final ZzRouteMapper routeMapper;
    private final ZzIchProjectMapper ichMapper;
    private final ZzRelicUnitMapper relicMapper;
    private final ZzProductMapper productMapper;
    private final ZzCouponMapper couponMapper;
    private final ZzTopicMapper topicMapper;
    private final ZzTopicSpotMapper topicSpotMapper;
    private final ZzTopicStrategyMapper topicStrategyMapper;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysOperLogMapper logMapper;
    private final ZzMessageMapper messageMapper;
    private final PasswordEncoder passwordEncoder;

    public List<ZzMerchant> merchants() {
        return merchantMapper.selectList(Wrappers.<ZzMerchant>lambdaQuery().orderByDesc(ZzMerchant::getCreateTime));
    }

    @Transactional
    public void saveMerchant(Dtos.MerchantRequest req) {
        merchantMapper.insert(ZzMerchant.builder().merchantName(req.getMerchantName()).creditCode(req.getCreditCode())
                .contactName(req.getContactName()).contactPhone(CryptoUtil.encrypt(req.getContactPhone()))
                .regionId(req.getRegionId()).licenseExpire(req.getLicenseExpire() == null ? null : LocalDate.parse(req.getLicenseExpire()))
                .status(0).build());
    }

    @Transactional
    public void auditMerchant(Long id, boolean pass) {
        ZzMerchant m = merchantMapper.selectById(id);
        if (m == null) throw new BizException(ErrorCode.PARAM_INVALID, "商户不存在");
        m.setStatus(pass ? 1 : 2);
        merchantMapper.updateById(m);
        if (!pass) {
            ticketMapper.selectList(Wrappers.<ZzTicketType>lambdaQuery().eq(ZzTicketType::getSpotId, 0))
                    .forEach(t -> { t.setStatus(0); ticketMapper.updateById(t); });
        }
    }

    public Map<String, Object> resources(String type) {
        return switch (type) {
            case "spot" -> Map.of("records", spotMapper.selectList(null));
            case "route" -> Map.of("records", routeMapper.selectList(null));
            case "ich" -> Map.of("records", ichMapper.selectList(Wrappers.<ZzIchProject>lambdaQuery().last("limit 200")));
            case "relic" -> Map.of("records", relicMapper.selectList(Wrappers.<ZzRelicUnit>lambdaQuery().last("limit 200")));
            case "product" -> Map.of("records", productMapper.selectList(null));
            default -> throw new BizException(ErrorCode.PARAM_INVALID, "未知资源类型");
        };
    }

    @Transactional
    public void deleteResource(String type, Long id) {
        switch (type) {
            case "spot" -> {
                long orders = orderCount(id);
                if (orders > 0) throw new BizException(ErrorCode.PARAM_INVALID, "该景点被 " + orders + " 条订单引用，禁止删除");
                spotMapper.deleteById(id);
            }
            case "route" -> routeMapper.deleteById(id);
            case "ich" -> ichMapper.deleteById(id);
            case "relic" -> relicMapper.deleteById(id);
            case "product" -> productMapper.deleteById(id);
            default -> throw new BizException(ErrorCode.PARAM_INVALID, "未知资源类型");
        }
    }

    private final ZzOrderMapper orderMapper;
    private long orderCount(Long spotId) {
        return orderMapper.selectCount(Wrappers.<ZzOrder>lambdaQuery().eq(ZzOrder::getSpotId, spotId));
    }

    public List<ZzTicketType> ticketTypes(Long spotId) {
        return ticketMapper.selectList(Wrappers.<ZzTicketType>lambdaQuery()
                .eq(spotId != null, ZzTicketType::getSpotId, spotId)
                .orderByAsc(ZzTicketType::getSpotId, ZzTicketType::getPrice));
    }

    public List<ZzTimeSlot> timeSlots(Long spotId, LocalDate date) {
        return slotMapper.selectList(Wrappers.<ZzTimeSlot>lambdaQuery()
                .eq(spotId != null, ZzTimeSlot::getSpotId, spotId)
                .eq(date != null, ZzTimeSlot::getSlotDate, date)
                .orderByDesc(ZzTimeSlot::getSlotDate, ZzTimeSlot::getStartTime));
    }

    @Transactional
    public void saveTicket(Dtos.TicketRequest req) {
        if (req.getPrice().compareTo(req.getOriginalPrice().multiply(BigDecimal.valueOf(1.2))) > 0) {
            throw new BizException(ErrorCode.PARAM_INVALID, "售价不得高于门市价 1.2 倍，上限 " +
                    req.getOriginalPrice().multiply(BigDecimal.valueOf(1.2)).setScale(2, BigDecimal.ROUND_HALF_UP));
        }
        ticketMapper.insert(ZzTicketType.builder().spotId(req.getSpotId()).name(req.getName())
                .price(req.getPrice()).originalPrice(req.getOriginalPrice()).audience(req.getAudience())
                .refundRule(1).refundDeadlineHour(24).stockType(2).perUserLimit(5).validDays(1)
                .status(req.getStatus() == null ? 1 : req.getStatus()).build());
    }

    @Transactional
    public void saveSlot(Dtos.SlotRequest req) {
        LocalDate date = LocalDate.parse(req.getSlotDate());
        long count = slotMapper.selectCount(Wrappers.<ZzTimeSlot>lambdaQuery()
                .eq(ZzTimeSlot::getSpotId, req.getSpotId()).eq(ZzTimeSlot::getSlotDate, date));
        if (count >= 6) throw new BizException(ErrorCode.PARAM_INVALID, "每日最多 6 个时段");
        ZzTimeSlot slot = new ZzTimeSlot();
        slot.setSpotId(req.getSpotId()); slot.setSlotDate(date);
        slot.setStartTime(java.time.LocalTime.parse(req.getStartTime()));
        slot.setEndTime(java.time.LocalTime.parse(req.getEndTime()));
        slot.setCapacity(req.getCapacity()); slot.setSoldCount(0); slot.setVersion(0);
        slot.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        slotMapper.insert(slot);
    }

    @Transactional
    public void updateSlot(Long id, Dtos.SlotRequest req) {
        ZzTimeSlot slot = slotMapper.selectById(id);
        if (slot == null) throw new BizException(ErrorCode.PARAM_INVALID, "时段不存在");
        int sold = slot.getSoldCount() == null ? 0 : slot.getSoldCount();
        if (req.getCapacity() < sold) throw new BizException(ErrorCode.PARAM_INVALID, "容量不得低于已售数量 " + sold);
        slot.setCapacity(req.getCapacity());
        if (sold > 0) slot.setStatus(1);
        slotMapper.updateById(slot);
    }

    public List<ZzCoupon> coupons() { return couponMapper.selectList(null); }

    @Transactional
    public void saveCoupon(Dtos.CouponRequest req) {
        couponMapper.insert(ZzCoupon.builder().couponName(req.getCouponName()).couponType(req.getCouponType())
                .thresholdAmount(req.getThresholdAmount() == null ? BigDecimal.ZERO : req.getThresholdAmount())
                .discountAmount(req.getDiscountAmount()).discountRate(req.getDiscountRate())
                .totalStock(req.getTotalStock()).remainStock(req.getTotalStock())
                .startTime(LocalDateTime.parse(req.getStartTime())).endTime(LocalDateTime.parse(req.getEndTime()))
                .status(1).build());
    }

    public List<ZzTopic> topics() { return topicMapper.selectList(null); }

    @Transactional
    public void saveTopic(Dtos.TopicRequest req) {
        if (req.getMainFlag() != null && req.getMainFlag() == 1) {
            long n = topicMapper.selectCount(Wrappers.<ZzTopic>lambdaQuery().eq(ZzTopic::getMainFlag, 1)
                    .eq(ZzTopic::getStatus, 1));
            if (n > 0) throw new BizException(ErrorCode.PARAM_INVALID, "同一时段首页最多 1 个主专题，请先替换");
        }
        ZzTopic t = ZzTopic.builder().topicName(req.getTopicName())
                .mainFlag(req.getMainFlag() == null ? 0 : req.getMainFlag())
                .startTime(LocalDateTime.parse(req.getStartTime())).endTime(LocalDateTime.parse(req.getEndTime()))
                .sortNo(req.getSortNo() == null ? 0 : req.getSortNo()).intro(req.getIntro()).status(1).build();
        topicMapper.insert(t);
        if (req.getSpotIds() != null) req.getSpotIds().forEach(id ->
                topicSpotMapper.insert(ZzTopicSpot.builder().topicId(t.getId()).spotId(id).build()));
        if (req.getStrategyIds() != null) req.getStrategyIds().forEach(id ->
                topicStrategyMapper.insert(ZzTopicStrategy.builder().topicId(t.getId()).strategyId(id).build()));
    }

    public List<SysUser> users() {
        return userMapper.selectList(null).stream().peek(u -> {
            u.setPassword(null);
            u.setIdCard(u.getIdCard() == null ? null : CryptoUtil.mask(u.getIdCard(), true));
            u.setPhone(u.getPhone() == null ? null : CryptoUtil.mask(u.getPhone(), false));
        }).toList();
    }

    @Transactional
    public void saveUser(String username, String password, Integer userType, Long roleId) {
        if (userMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username)) != null) {
            throw new BizException(ErrorCode.PARAM_INVALID, "账号已存在");
        }
        SysUser u = SysUser.builder().username(username).password(passwordEncoder.encode(password))
                .realName(username).userType(userType).status(1).pointBalance(0).memberLevel(1).build();
        userMapper.insert(u);
        if (roleId != null) userRoleMapper.insert(SysUserRole.builder().userId(u.getId()).roleId(roleId).build());
        log("新增管理员", username);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (id.equals(CurrentUser.id())) throw new BizException(ErrorCode.PARAM_INVALID, "不能删除自身账号");
        userMapper.deleteById(id);
        log("删除管理员", String.valueOf(id));
    }

    public List<SysOperLog> logs() {
        return logMapper.selectList(Wrappers.<SysOperLog>lambdaQuery().orderByDesc(SysOperLog::getCreateTime).last("limit 200"));
    }

    public void log(String action, String detail) {
        logMapper.insert(SysOperLog.builder().userId(currentOrZero())
                .operator(CurrentUser.get().getUsername()).apiPath(action)
                .paramSummary(detail).result("success").costMs(0).build());
    }

    private Long currentOrZero() {
        try { return CurrentUser.id(); } catch (Exception e) { return 0L; }
    }

    public void sendMessage(Long userId, String type, String title, String content) {
        messageMapper.insert(ZzMessage.builder().userId(userId).msgType(type).title(title).content(content).build());
    }
}
