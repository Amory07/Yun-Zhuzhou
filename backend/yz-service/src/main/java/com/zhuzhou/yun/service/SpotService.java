package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhuzhou.yun.common.*;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.domain.vo.Vos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SpotService extends CrudService<ZzScenicSpot, ZzScenicSpotMapper> {
    private final ZzScenicSpotMapper mapper;
    private final ZzTicketTypeMapper ticketMapper;
    private final ZzTimeSlotMapper slotMapper;
    private final ZzCommentMapper commentMapper;
    private final ZzOrderMapper orderMapper;
    private final ZzTopicMapper topicMapper;
    private final ZzSpotHourlyStatMapper statMapper;
    private final ZzMessageMapper messageMapper;
    private final RecommendService recommendService;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    @Override protected ZzScenicSpotMapper mapper() { return mapper; }

    public PageResult<ZzScenicSpot> search(Dtos.SpotQuery q) {
        LambdaQueryWrapper<ZzScenicSpot> w = Wrappers.lambdaQuery();
        w.eq(ZzScenicSpot::getStatus, 1);
        if (q.getKeyword() != null && !q.getKeyword().trim().isEmpty()) {
            String kw = q.getKeyword().trim();
            w.and(x -> x.like(ZzScenicSpot::getName, kw).or().like(ZzScenicSpot::getAddress, kw)
                    .or().like(ZzScenicSpot::getIntro, kw));
        }
        if (q.getRegionId() != null) w.eq(ZzScenicSpot::getRegionId, q.getRegionId());
        if (q.getLevel() != null) w.eq(ZzScenicSpot::getLevel, q.getLevel());
        if (q.getTheme() != null && !q.getTheme().trim().isEmpty()) w.eq(ZzScenicSpot::getTheme, q.getTheme());
        if (q.getMinPrice() != null || q.getMaxPrice() != null) {
            List<Long> ids = ticketMapper.selectList(Wrappers.<ZzTicketType>lambdaQuery()
                            .ge(q.getMinPrice() != null, ZzTicketType::getPrice, q.getMinPrice())
                            .le(q.getMaxPrice() != null, ZzTicketType::getPrice, q.getMaxPrice()))
                    .stream().map(ZzTicketType::getSpotId).distinct().toList();
            if (ids.isEmpty()) return PageResult.empty(q.getPageNum(), q.getPageSize());
            w.in(ZzScenicSpot::getId, ids);
        }
        String sort = q.getSort() == null ? "composite" : q.getSort();
        switch (sort) {
            case "hot" -> w.orderByDesc(ZzScenicSpot::getHotScore);
            case "priceAsc" -> w.orderByAsc(ZzScenicSpot::getId);
            case "priceDesc" -> w.orderByDesc(ZzScenicSpot::getId);
            default -> w.orderByDesc(ZzScenicSpot::getSortNo, ZzScenicSpot::getLevel);
        }
        PageResult<ZzScenicSpot> result = page(q, w);
        if (result.getRecords().isEmpty() && q.getRegionId() != null) {
            result.setRecords(mapper.selectList(Wrappers.<ZzScenicSpot>lambdaQuery()
                    .eq(ZzScenicSpot::getStatus, 1).eq(ZzScenicSpot::getRegionId, q.getRegionId())
                    .orderByDesc(ZzScenicSpot::getHotScore).last("limit 6")));
            result.setTotal(result.getRecords().size());
        }
        return result;
    }

    public Vos.HomeVO home() {
        Vos.HomeVO vo = new Vos.HomeVO();
        vo.setBanners(mapper.selectList(Wrappers.<ZzScenicSpot>lambdaQuery()
                .eq(ZzScenicSpot::getStatus, 1).ge(ZzScenicSpot::getLevel, 4)
                .orderByDesc(ZzScenicSpot::getSortNo).last("limit 5")));
        vo.setThemes(List.of(
                Map.of("code", "古", "label", "始祖文化"), Map.of("code", "绿", "label", "生态康养"),
                Map.of("code", "红", "label", "红色初心"), Map.of("code", "蓝", "label", "工业文明"),
                Map.of("code", "橙", "label", "主题游乐")));
        vo.setRecommends(mapper.selectList(Wrappers.<ZzScenicSpot>lambdaQuery()
                .eq(ZzScenicSpot::getStatus, 1).orderByDesc(ZzScenicSpot::getHotScore).last("limit 6")));
        vo.setTopics(topicMapper.selectList(Wrappers.<ZzTopic>lambdaQuery()
                .eq(ZzTopic::getStatus, 1).le(ZzTopic::getStartTime, LocalDateTime.now())
                .ge(ZzTopic::getEndTime, LocalDateTime.now()).orderByDesc(ZzTopic::getSortNo)));
        return vo;
    }

    public Vos.SpotDetailVO detail(Long id) {
        String key = "spot:detail:" + id;
        try {
            String cached = redis.opsForValue().get(key);
            if (cached != null) return objectMapper.readValue(cached, Vos.SpotDetailVO.class);
        } catch (Exception e) { log.warn("detail cache read failed {}", id, e); }

        ZzScenicSpot spot = get(id);
        if (spot.getStatus() != 1) throw new BizException(ErrorCode.PARAM_INVALID, "景点已下架");
        spot.setViewCount((spot.getViewCount() == null ? 0 : spot.getViewCount()) + 1);
        mapper.updateById(spot);

        Vos.SpotDetailVO vo = new Vos.SpotDetailVO();
        vo.setSpot(spot);
        vo.setTicketTypes(ticketMapper.selectList(Wrappers.<ZzTicketType>lambdaQuery()
                .eq(ZzTicketType::getSpotId, id).eq(ZzTicketType::getStatus, 1).orderByAsc(ZzTicketType::getPrice)));
        vo.setNearby(mapper.selectList(Wrappers.<ZzScenicSpot>lambdaQuery()
                .eq(ZzScenicSpot::getStatus, 1).ne(ZzScenicSpot::getId, id)
                .and(w -> w.eq(ZzScenicSpot::getRegionId, spot.getRegionId()).or().eq(ZzScenicSpot::getTheme, spot.getTheme()))
                .orderByDesc(ZzScenicSpot::getHotScore).last("limit 3")));
        vo.setComments(commentMapper.selectList(Wrappers.<ZzComment>lambdaQuery()
                .eq(ZzComment::getTargetType, "spot").eq(ZzComment::getTargetId, id)
                .eq(ZzComment::getAuditStatus, 1).orderByDesc(ZzComment::getCreateTime).last("limit 5")));
        vo.setRecommends(recommendService.recommend(id, spot.getRegionId(), spot.getTheme(), 6));

        recordHour(spot);
        try {
            redis.opsForValue().set(key, objectMapper.writeValueAsString(vo), 5, TimeUnit.MINUTES);
        } catch (Exception e) { log.warn("detail cache write failed {}", id, e); }
        return vo;
    }

    private void recordHour(ZzScenicSpot spot) {
        LocalDateTime hour = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        ZzSpotHourlyStat stat = statMapper.selectOne(Wrappers.<ZzSpotHourlyStat>lambdaQuery()
                .eq(ZzSpotHourlyStat::getSpotId, spot.getId()).eq(ZzSpotHourlyStat::getStatHour, hour));
        if (stat == null) {
            stat = ZzSpotHourlyStat.builder().spotId(spot.getId()).statHour(hour).pv(1L).fav(0).ord(0)
                    .payAmount(BigDecimal.ZERO).build();
            statMapper.insert(stat);
        } else {
            stat.setPv((stat.getPv() == null ? 0 : stat.getPv()) + 1);
            statMapper.updateById(stat);
        }
    }

    public List<Vos.TicketVO> slots(Long id, LocalDate date) {
        ZzScenicSpot spot = get(id);
        List<ZzTimeSlot> slots = slotMapper.selectList(Wrappers.<ZzTimeSlot>lambdaQuery()
                .eq(ZzTimeSlot::getSpotId, id).eq(ZzTimeSlot::getSlotDate, date)
                .eq(ZzTimeSlot::getStatus, 1).orderByAsc(ZzTimeSlot::getStartTime));
        List<ZzTicketType> tickets = ticketMapper.selectList(Wrappers.<ZzTicketType>lambdaQuery()
                .eq(ZzTicketType::getSpotId, id).eq(ZzTicketType::getStatus, 1));
        return slots.stream().map(s -> {
            Vos.TicketVO vo = new Vos.TicketVO();
            vo.setSlotId(s.getId());
            vo.setSlotDate(s.getSlotDate().toString());
            vo.setStartTime(s.getStartTime().toString());
            vo.setEndTime(s.getEndTime().toString());
            vo.setCapacity(s.getCapacity());
            String stockKey = AppConstants.REDIS_STOCK_KEY + s.getId();
            String sold = redis.opsForValue().get(stockKey + ":sold");
            int soldCount = sold == null ? (s.getSoldCount() == null ? 0 : s.getSoldCount()) : Integer.parseInt(sold);
            vo.setRemain(Math.max(0, s.getCapacity() - soldCount));
            vo.setTicketTypes(tickets);
            return vo;
        }).toList();
    }

    /** 每 30 分钟重算热度分：H=0.40ln(1+PV)+0.25ln(1+FAV)+0.20ln(1+ORD)+0.15R */
    public void recalculateHotScores() {
        List<ZzScenicSpot> spots = mapper.selectList(Wrappers.<ZzScenicSpot>lambdaQuery().eq(ZzScenicSpot::getStatus, 1));
        redis.delete(AppConstants.REDIS_HOT_KEY);
        for (ZzScenicSpot spot : spots) {
            long ord = orderMapper.selectCount(Wrappers.<ZzOrder>lambdaQuery()
                    .eq(ZzOrder::getSpotId, spot.getId()).in(ZzOrder::getStatus,
                            List.of(1, 2, 3, 5, 6)));
            double pv = spot.getViewCount() == null ? 0 : spot.getViewCount();
            double fav = spot.getFavoriteCount() == null ? 0 : spot.getFavoriteCount();
            double r = spot.getScore() == null ? 5.0 : spot.getScore().doubleValue();
            double h = 0.40 * Math.log1p(pv) + 0.25 * Math.log1p(fav)
                    + 0.20 * Math.log1p(ord) + 0.15 * r;
            BigDecimal score = BigDecimal.valueOf(h).setScale(4, RoundingMode.HALF_UP);
            spot.setHotScore(score);
            mapper.updateById(spot);
            redis.opsForZSet().add(AppConstants.REDIS_HOT_KEY, String.valueOf(spot.getId()), h);
        }
        redis.delete("spot:detail:*");
    }

    public List<Vos.HotSpotVO> hotRanking(int limit) {
        Set<String> ids = redis.opsForZSet().reverseRange(AppConstants.REDIS_HOT_KEY, 0, limit - 1);
        if (ids == null || ids.isEmpty()) {
            return mapper.selectList(Wrappers.<ZzScenicSpot>lambdaQuery().eq(ZzScenicSpot::getStatus, 1)
                            .orderByDesc(ZzScenicSpot::getHotScore).last("limit " + limit))
                    .stream().map(this::toHotVO).toList();
        }
        return ids.stream().map(id -> mapper.selectById(Long.valueOf(id))).filter(Objects::nonNull).map(this::toHotVO).toList();
    }

    private Vos.HotSpotVO toHotVO(ZzScenicSpot s) {
        Vos.HotSpotVO vo = new Vos.HotSpotVO();
        vo.setSpotId(s.getId()); vo.setName(s.getName()); vo.setHotScore(s.getHotScore());
        vo.setPv(s.getViewCount()); vo.setFav(s.getFavoriteCount()); vo.setScore(s.getScore());
        long ord = orderMapper.selectCount(Wrappers.<ZzOrder>lambdaQuery().eq(ZzOrder::getSpotId, s.getId())
                .in(ZzOrder::getStatus, List.of(1, 2, 3, 5, 6)));
        vo.setOrd((int) ord);
        vo.setIsNew(s.getCreateTime() != null && s.getCreateTime().isAfter(LocalDateTime.now().minusDays(7)));
        return vo;
    }
}
