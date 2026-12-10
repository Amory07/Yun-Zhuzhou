package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.domain.vo.Vos;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/** 混合推荐：S=0.55CF+0.30TAG+0.15Hnorm；新用户按 0.6TAG+0.4Hnorm。 */
@Service
@RequiredArgsConstructor
public class RecommendService {
    private final ZzScenicSpotMapper spotMapper;
    private final ZzOrderMapper orderMapper;
    private final ZzFavoriteMapper favoriteMapper;
    private final ZzLikeMapper likeMapper;
    private final ZzCheckInMapper checkInMapper;
    private final ZzSpotTagMapper spotTagMapper;
    private final ZzTagMapper tagMapper;

    public List<Vos.RecommendVO> recommend(Long currentSpotId, Long regionId, String theme, int limit) {
        var query = Wrappers.<ZzScenicSpot>lambdaQuery()
                .eq(ZzScenicSpot::getStatus, 1)
                .ne(currentSpotId != null, ZzScenicSpot::getId, currentSpotId);
        if (regionId != null || (theme != null && !theme.trim().isEmpty())) {
            query.and(w -> w.eq(regionId != null, ZzScenicSpot::getRegionId, regionId)
                    .or().eq(theme != null && !theme.trim().isEmpty(), ZzScenicSpot::getTheme, theme));
        }
        List<ZzScenicSpot> candidates = spotMapper.selectList(query);
        if (candidates.isEmpty()) return List.of();

        Long userId = currentUserOrNull();
        Map<Long, Set<Long>> matrix = interactionMatrix(userId);
        Set<Long> mySpots = userId == null ? Set.of() : matrix.getOrDefault(userId, Set.of());
        boolean newUser = mySpots.isEmpty();
        Set<Long> myTags = tagsOfSpots(mySpots);

        Map<Long, Double> hot = new HashMap<>();
        double min = Double.MAX_VALUE, max = Double.MIN_VALUE;
        for (ZzScenicSpot s : candidates) {
            double h = s.getHotScore() == null ? 0 : s.getHotScore().doubleValue();
            hot.put(s.getId(), h);
            min = Math.min(min, h); max = Math.max(max, h);
        }
        double range = max - min;

        List<Vos.RecommendVO> result = new ArrayList<>();
        for (ZzScenicSpot s : candidates) {
            double tag = Math.min(1.0, 0.5 * intersectionSize(myTags, tagsOfSpots(Set.of(s.getId()))));
            double hnorm = range == 0 ? 1.0 : (hot.get(s.getId()) - min) / range;
            double cf = newUser ? 0 : cfScore(userId, s.getId(), matrix);
            double score = newUser ? 0.6 * tag + 0.4 * hnorm : 0.55 * cf + 0.30 * tag + 0.15 * hnorm;
            Vos.RecommendVO vo = new Vos.RecommendVO();
            vo.setSpotId(s.getId()); vo.setName(s.getName());
            vo.setScore(BigDecimal.valueOf(score).setScale(4, RoundingMode.HALF_UP));
            vo.setReason(!newUser && cf > 0 ? "协同过滤" : (tag > 0 ? "同主题" : "热门"));
            result.add(vo);
        }
        return result.stream().sorted(Comparator.comparing(Vos.RecommendVO::getScore).reversed()).limit(limit).toList();
    }

    private Long currentUserOrNull() {
        try { return CurrentUser.id(); } catch (Exception e) { return null; }
    }

    /** 最近 20 个行为构造用户—景点交互集合。 */
    private Map<Long, Set<Long>> interactionMatrix(Long excludeUserId) {
        Map<Long, Set<Long>> m = new HashMap<>();
        orderMapper.selectList(Wrappers.<ZzOrder>lambdaQuery().in(ZzOrder::getStatus, List.of(1, 2, 3))
                        .orderByDesc(ZzOrder::getCreateTime).last("limit 1000"))
                .forEach(o -> m.computeIfAbsent(o.getUserId(), k -> new HashSet<>()).add(o.getSpotId()));
        favoriteMapper.selectList(Wrappers.<ZzFavorite>lambdaQuery().eq(ZzFavorite::getTargetType, "spot"))
                .forEach(f -> m.computeIfAbsent(f.getUserId(), k -> new HashSet<>()).add(f.getTargetId()));
        likeMapper.selectList(Wrappers.<ZzLike>lambdaQuery().eq(ZzLike::getTargetType, "spot"))
                .forEach(l -> m.computeIfAbsent(l.getUserId(), k -> new HashSet<>()).add(l.getTargetId()));
        checkInMapper.selectList(Wrappers.<ZzCheckIn>lambdaQuery())
                .forEach(c -> m.computeIfAbsent(c.getUserId(), k -> new HashSet<>()).add(c.getSpotId()));
        return m;
    }

    private double cfScore(Long userId, Long spotId, Map<Long, Set<Long>> matrix) {
        Set<Long> mine = matrix.getOrDefault(userId, Set.of());
        if (mine.isEmpty()) return 0;
        double sum = 0, simSum = 0;
        for (Map.Entry<Long, Set<Long>> e : matrix.entrySet()) {
            if (e.getKey().equals(userId)) continue;
            double sim = cosine(mine, e.getValue());
            if (sim > 0 && e.getValue().contains(spotId)) { sum += sim; simSum += Math.abs(sim); }
        }
        return simSum == 0 ? 0 : sum / simSum;
    }

    private double cosine(Set<Long> a, Set<Long> b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        return (double) intersectionSize(a, b) / Math.sqrt((double) a.size() * b.size());
    }

    private Set<Long> tagsOfSpots(Set<Long> spotIds) {
        if (spotIds.isEmpty()) return Set.of();
        return spotTagMapper.selectList(Wrappers.<ZzSpotTag>lambdaQuery().in(ZzSpotTag::getSpotId, spotIds))
                .stream().map(ZzSpotTag::getTagId).collect(Collectors.toSet());
    }

    private int intersectionSize(Set<Long> a, Set<Long> b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        Set<Long> small = a.size() <= b.size() ? a : b;
        Set<Long> big = small == a ? b : a;
        int n = 0;
        for (Long x : small) if (big.contains(x)) n++;
        return n;
    }
}
