package com.zhuzhou.yun.job;

import com.zhuzhou.yun.common.TraceContext;
import com.zhuzhou.yun.domain.entity.ZzOrder;
import com.zhuzhou.yun.service.AnalyticsService;
import com.zhuzhou.yun.service.OrderService;
import com.zhuzhou.yun.service.SpotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/** 定时任务：关单、热度重算、日统计、核销完成与审核超时。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledJobs {
    private final OrderService orderService;
    private final SpotService spotService;
    private final AnalyticsService analyticsService;

    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void closeExpiredOrders() {
        TraceContext.traceId();
        List<ZzOrder> orders = orderService.timeoutOrders();
        orders.forEach(o -> orderService.cancel(o.getId(), "超时未支付"));
        if (!orders.isEmpty()) log.info("closed {} expired orders", orders.size());
    }

    @Scheduled(fixedDelay = 1800000, initialDelay = 60000)
    public void recalculateHotScore() {
        spotService.recalculateHotScores();
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void finishVerifiedAndDailyStat() {
        orderService.finishVerified();
        analyticsService.dailyStat();
    }
}
