package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhuzhou.yun.common.CryptoUtil;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.domain.vo.Vos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final ZzOrderMapper orderMapper;
    private final ZzVerifyRecordMapper verifyMapper;
    private final ZzSpotHourlyStatMapper statMapper;
    private final ZzScenicSpotMapper spotMapper;

    public Vos.AnalyticsOverviewVO overview() {
        LocalDateTime today = LocalDate.now().atStartOfDay();
        long orders = orderMapper.selectCount(Wrappers.<ZzOrder>lambdaQuery().ge(ZzOrder::getCreateTime, today));
        long verified = verifyMapper.selectCount(Wrappers.<ZzVerifyRecord>lambdaQuery()
                .eq(ZzVerifyRecord::getResult, 1).ge(ZzVerifyRecord::getCreateTime, today));
        long inPark = orderMapper.selectCount(Wrappers.<ZzOrder>lambdaQuery().eq(ZzOrder::getStatus, 2)
                .ge(ZzOrder::getVerifyTime, today));
        BigDecimal revenue = orderMapper.selectList(Wrappers.<ZzOrder>lambdaQuery()
                        .eq(ZzOrder::getStatus, 1).ge(ZzOrder::getPayTime, today))
                .stream().map(ZzOrder::getPayAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long pv = statMapper.selectList(Wrappers.<ZzSpotHourlyStat>lambdaQuery().ge(ZzSpotHourlyStat::getStatHour, today))
                .stream().mapToLong(s -> s.getPv() == null ? 0 : s.getPv()).sum();
        BigDecimal rate = pv == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(orders).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(pv), 2, RoundingMode.HALF_UP);
        Vos.AnalyticsOverviewVO vo = new Vos.AnalyticsOverviewVO();
        vo.setTodayOrders(orders); vo.setTodayVerified(verified); vo.setInPark(inPark);
        vo.setTodayRevenue(revenue); vo.setConversionRate(rate); vo.setDelayed(false);
        return vo;
    }

    public List<Map<String, Object>> trend(int days) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            long count = orderMapper.selectCount(Wrappers.<ZzOrder>lambdaQuery()
                    .ge(ZzOrder::getCreateTime, date.atStartOfDay())
                    .lt(ZzOrder::getCreateTime, date.plusDays(1).atStartOfDay()));
            out.add(Map.of("date", date.toString(), "count", count));
        }
        return out;
    }

    /** 按手机号归属地省级聚合，取前 10，本市单列；无法识别归入“其他”。 */
    public List<Map<String, Object>> origin() {
        Map<String, Long> counter = new HashMap<>();
        orderMapper.selectList(Wrappers.<ZzOrder>lambdaQuery().ge(ZzOrder::getCreateTime, LocalDate.now().minusDays(30).atStartOfDay()))
                .forEach(o -> {
                    String phone = CryptoUtil.decrypt(o.getVisitorPhone());
                    String p = provinceOf(phone);
                    counter.merge(p, 1L, Long::sum);
                });
        return counter.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(10).map(e -> Map.<String, Object>of("province", e.getKey(), "count", e.getValue())).toList();
    }

    private String provinceOf(String phone) {
        if (phone == null || phone.length() < 3) return "其他";
        String p = phone.substring(0, 3);
        Map<String, String> map = Map.ofEntries(
                Map.entry("130", "河北"), Map.entry("131", "河北"), Map.entry("132", "河北"),
                Map.entry("133", "湖南"), Map.entry("135", "湖南"), Map.entry("136", "湖南"),
                Map.entry("137", "湖南"), Map.entry("138", "湖南"), Map.entry("139", "湖南"),
                Map.entry("150", "湖南"), Map.entry("151", "湖南"), Map.entry("152", "内蒙古"),
                Map.entry("155", "湖南"), Map.entry("156", "湖南"), Map.entry("157", "湖南"),
                Map.entry("158", "湖南"), Map.entry("159", "湖南"), Map.entry("186", "湖南"),
                Map.entry("187", "湖南"), Map.entry("188", "湖南"), Map.entry("189", "湖南"));
        return map.getOrDefault(p, "其他");
    }

    /** 曝光—详情—下单—支付—核销五段漏斗，任一段为 0 时后续转化率显示 "—"。 */
    public List<Map<String, Object>> funnel() {
        long exposure = statMapper.selectList(Wrappers.<ZzSpotHourlyStat>lambdaQuery()
                        .ge(ZzSpotHourlyStat::getStatHour, LocalDate.now().minusDays(30).atStartOfDay()))
                .stream().mapToLong(s -> s.getPv() == null ? 0 : s.getPv()).sum();
        long detail = exposure;
        long created = orderMapper.selectCount(Wrappers.<ZzOrder>lambdaQuery()
                .ge(ZzOrder::getCreateTime, LocalDate.now().minusDays(30).atStartOfDay()));
        long paid = orderMapper.selectCount(Wrappers.<ZzOrder>lambdaQuery()
                .in(ZzOrder::getStatus, List.of(1, 2, 3, 5, 6))
                .ge(ZzOrder::getCreateTime, LocalDate.now().minusDays(30).atStartOfDay()));
        long verified = verifyMapper.selectCount(Wrappers.<ZzVerifyRecord>lambdaQuery().eq(ZzVerifyRecord::getResult, 1)
                .ge(ZzVerifyRecord::getCreateTime, LocalDate.now().minusDays(30).atStartOfDay()));
        long[] values = {exposure, detail, created, paid, verified};
        String[] names = {"曝光", "详情", "下单", "支付", "核销"};
        List<Map<String, Object>> out = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("stage", names[i]);
            m.put("count", values[i]);
            m.put("rate", i == 0 || values[i - 1] == 0 ? "—" :
                    BigDecimal.valueOf(values[i]).multiply(BigDecimal.valueOf(100))
                            .divide(BigDecimal.valueOf(values[i - 1]), 2, RoundingMode.HALF_UP).toString() + "%");
            out.add(m);
        }
        return out;
    }

    public void dailyStat() {
        LocalDateTime hour = LocalDateTime.now().minusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        spotMapper.selectList(Wrappers.<ZzScenicSpot>lambdaQuery().eq(ZzScenicSpot::getStatus, 1))
                .forEach(s -> {
                    long pv = statMapper.selectList(Wrappers.<ZzSpotHourlyStat>lambdaQuery()
                                    .eq(ZzSpotHourlyStat::getSpotId, s.getId())
                                    .ge(ZzSpotHourlyStat::getStatHour, hour))
                            .stream().mapToLong(x -> x.getPv() == null ? 0 : x.getPv()).sum();
                    statMapper.insert(ZzSpotHourlyStat.builder().spotId(s.getId()).statHour(hour).pv(pv).build());
                });
    }
}
