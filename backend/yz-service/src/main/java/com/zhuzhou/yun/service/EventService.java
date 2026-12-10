package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhuzhou.yun.common.BizException;
import com.zhuzhou.yun.common.CodeUtil;
import com.zhuzhou.yun.common.ErrorCode;
import com.zhuzhou.yun.common.CryptoUtil;
import com.zhuzhou.yun.domain.entity.ZzEvent;
import com.zhuzhou.yun.domain.entity.ZzEventOrder;
import com.zhuzhou.yun.domain.entity.ZzEventTicket;
import com.zhuzhou.yun.domain.mapper.ZzEventMapper;
import com.zhuzhou.yun.domain.mapper.ZzEventOrderMapper;
import com.zhuzhou.yun.domain.mapper.ZzEventTicketMapper;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 株洲特色文体活动：厂BA、湘超 —— 介绍、票种与购票 */
@Service
@RequiredArgsConstructor
public class EventService {
    private final ZzEventMapper eventMapper;
    private final ZzEventTicketMapper ticketMapper;
    private final ZzEventOrderMapper orderMapper;
    private final ObjectMapper objectMapper;

    public List<Map<String, Object>> list() {
        return eventMapper.selectList(Wrappers.<ZzEvent>lambdaQuery()
                        .eq(ZzEvent::getStatus, 1).orderByAsc(ZzEvent::getId))
                .stream().map(e -> {
                    Map<String, Object> m = toEventMap(e);
                    m.put("tickets", tickets(e.getId()));
                    return m;
                }).toList();
    }

    public Map<String, Object> detail(Long id) {
        ZzEvent e = eventMapper.selectById(id);
        if (e == null || e.getStatus() != 1) throw new BizException(ErrorCode.NOT_FOUND, "活动不存在或已下架");
        Map<String, Object> m = toEventMap(e);
        m.put("tickets", tickets(id));
        return m;
    }

    public List<ZzEventTicket> tickets(Long eventId) {
        return ticketMapper.selectList(Wrappers.<ZzEventTicket>lambdaQuery()
                .eq(ZzEventTicket::getEventId, eventId)
                .eq(ZzEventTicket::getStatus, 1)
                .orderByAsc(ZzEventTicket::getId));
    }

    /** 下单：以 sold_count 做乐观锁，避免超卖 */
    @Transactional
    public Map<String, Object> createOrder(Long eventId, Long ticketId, Integer quantity,
                                           String visitorName, String visitorIdCard, String visitorPhone) {
        ZzEvent event = eventMapper.selectById(eventId);
        if (event == null || event.getStatus() != 1) throw new BizException(ErrorCode.NOT_FOUND, "活动不存在或已下架");
        ZzEventTicket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null || !eventId.equals(ticket.getEventId()) || ticket.getStatus() != 1) {
            throw new BizException(ErrorCode.PARAM_INVALID, "票种不存在或已停售");
        }
        int qty = quantity == null || quantity < 1 ? 1 : Math.min(quantity, 5);
        int sold = ticket.getSoldCount() == null ? 0 : ticket.getSoldCount();
        int capacity = ticket.getCapacity() == null ? 0 : ticket.getCapacity();
        if (sold + qty > capacity) throw new BizException(ErrorCode.STOCK_NOT_ENOUGH, "活动票库存不足，请刷新余量");

        LambdaUpdateWrapper<ZzEventTicket> uw = Wrappers.<ZzEventTicket>lambdaUpdate()
                .eq(ZzEventTicket::getId, ticketId)
                .eq(ZzEventTicket::getSoldCount, sold)
                .setSql("sold_count = sold_count + " + qty);
        if (ticketMapper.update(null, uw) == 0) {
            throw new BizException(ErrorCode.STOCK_NOT_ENOUGH, "库存冲突，请重试");
        }

        BigDecimal total = ticket.getPrice().multiply(BigDecimal.valueOf(qty));
        ZzEventOrder order = ZzEventOrder.builder()
                .orderNo(CodeUtil.orderNo()).eventId(eventId).ticketId(ticketId)
                .userId(CurrentUser.id()).ticketName(ticket.getTicketName()).quantity(qty)
                .visitorName(visitorName)
                .visitorIdCard(CryptoUtil.encrypt(visitorIdCard))
                .visitorPhone(CryptoUtil.encrypt(visitorPhone))
                .unitPrice(ticket.getPrice()).totalAmount(total).payAmount(total)
                .status(0).qrCode(CodeUtil.qrCode())
                .expireTime(LocalDateTime.now().plusMinutes(30)).build();
        orderMapper.insert(order);
        return toOrderMap(order);
    }

    /** 沙箱支付：0 → 1 */
    @Transactional
    public Map<String, Object> pay(Long orderId) {
        ZzEventOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BizException(ErrorCode.NOT_FOUND, "活动订单不存在");
        if (!order.getUserId().equals(CurrentUser.id())) throw new BizException(ErrorCode.NO_PERMISSION);
        if (order.getStatus() == 1) return toOrderMap(order);
        if (order.getStatus() != 0) throw new BizException(ErrorCode.STATUS_NOT_ALLOWED);
        if (order.getExpireTime() != null && order.getExpireTime().isBefore(LocalDateTime.now())) {
            order.setStatus(4);
            orderMapper.updateById(order);
            throw new BizException(ErrorCode.STATUS_NOT_ALLOWED, "订单已超时取消");
        }
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return toOrderMap(order);
    }

    /** 取消未支付订单并回滚库存 */
    @Transactional
    public Map<String, Object> cancel(Long orderId) {
        ZzEventOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BizException(ErrorCode.NOT_FOUND, "活动订单不存在");
        if (!order.getUserId().equals(CurrentUser.id())) throw new BizException(ErrorCode.NO_PERMISSION);
        if (order.getStatus() != 0) throw new BizException(ErrorCode.STATUS_NOT_ALLOWED);
        order.setStatus(4);
        orderMapper.updateById(order);
        ticketMapper.update(null, Wrappers.<ZzEventTicket>lambdaUpdate()
                .eq(ZzEventTicket::getId, order.getTicketId())
                .setSql("sold_count = GREATEST(0, sold_count - " + order.getQuantity() + ")"));
        return toOrderMap(order);
    }

    public List<Map<String, Object>> myOrders() {
        return orderMapper.selectList(Wrappers.<ZzEventOrder>lambdaQuery()
                        .eq(ZzEventOrder::getUserId, CurrentUser.id())
                        .orderByDesc(ZzEventOrder::getId))
                .stream().map(this::toOrderMap).toList();
    }

    public List<Map<String, Object>> allOrders() {
        return orderMapper.selectList(Wrappers.<ZzEventOrder>lambdaQuery()
                        .orderByDesc(ZzEventOrder::getId))
                .stream().map(this::toOrderMap).toList();
    }

    private Map<String, Object> toEventMap(ZzEvent e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", e.getId());
        m.put("eventName", e.getEventName());
        m.put("place", e.getPlace());
        m.put("startTime", e.getStartTime());
        m.put("endTime", e.getEndTime());
        m.put("coverUrl", e.getCoverUrl());
        m.put("status", e.getStatus());
        try {
            Map<String, Object> intro = objectMapper.readValue(e.getIntro(), new TypeReference<>() {});
            m.putAll(intro);
        } catch (Exception ex) {
            m.put("summary", e.getIntro());
            m.put("detail", e.getIntro());
            m.put("images", List.of());
        }
        return m;
    }

    private Map<String, Object> toOrderMap(ZzEventOrder o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getId());
        m.put("orderNo", o.getOrderNo());
        m.put("eventId", o.getEventId());
        ZzEvent e = eventMapper.selectById(o.getEventId());
        m.put("eventName", e == null ? "" : e.getEventName());
        m.put("ticketId", o.getTicketId());
        m.put("ticketName", o.getTicketName());
        m.put("visitorName", o.getVisitorName());
        m.put("visitorIdCard", CryptoUtil.mask(o.getVisitorIdCard(), true));
        m.put("visitorPhone", CryptoUtil.mask(o.getVisitorPhone(), false));
        m.put("quantity", o.getQuantity());
        m.put("unitPrice", o.getUnitPrice());
        m.put("totalAmount", o.getTotalAmount());
        m.put("payAmount", o.getPayAmount());
        m.put("status", o.getStatus());
        m.put("qrCode", o.getQrCode());
        m.put("expireTime", o.getExpireTime());
        m.put("payTime", o.getPayTime());
        return m;
    }
}
