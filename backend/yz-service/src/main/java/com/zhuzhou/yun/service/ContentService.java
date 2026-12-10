package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhuzhou.yun.common.*;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.enums.BizEnums;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContentService {
    private final ZzStrategyMapper strategyMapper;
    private final ZzStrategyImageMapper imageMapper;
    private final ZzCommentMapper commentMapper;
    private final ZzLikeMapper likeMapper;
    private final ZzFavoriteMapper favoriteMapper;
    private final ZzReportMapper reportMapper;
    private final ZzMessageMapper messageMapper;

    @Transactional
    public ZzStrategy publish(Dtos.StrategyRequest req) {
        // 测试模式：标题、正文、配图数量均不做长度/格式限制，空值按空串处理
        String title = req.getTitle() == null ? "" : req.getTitle();
        String content = req.getContent() == null ? "" : req.getContent();
        ZzStrategy s = ZzStrategy.builder().title(title).authorId(CurrentUser.id())
                .spotId(req.getSpotId()).theme(req.getTheme()).coverUrl(req.getCoverUrl())
                .content(content).imageCount(req.getImages() == null ? 0 : req.getImages().size())
                .auditStatus(0).viewCount(0L).likeCount(0).topFlag(0).build();
        strategyMapper.insert(s);
        if (req.getImages() != null) {
            int i = 1;
            for (String url : req.getImages()) {
                imageMapper.insert(ZzStrategyImage.builder().strategyId(s.getId()).imageUrl(url).sortNo(i++).build());
            }
        }
        return s;
    }

    public List<ZzStrategy> published(Dtos.PageQuery q) {
        return strategyMapper.selectList(Wrappers.<ZzStrategy>lambdaQuery()
                .eq(ZzStrategy::getAuditStatus, 1).orderByDesc(ZzStrategy::getTopFlag, ZzStrategy::getCreateTime)
                .last("limit " + Math.min(q.getPageSize() == null ? 10 : q.getPageSize(), 50)));
    }

    public ZzStrategy detail(Long id) {
        ZzStrategy s = strategyMapper.selectById(id);
        if (s == null) throw new BizException(ErrorCode.PARAM_INVALID, "攻略不存在");
        if (s.getAuditStatus() != 1 && !CurrentUser.isManager()
                && (currentOrZero() != s.getAuthorId())) throw new BizException(ErrorCode.NO_PERMISSION);
        s.setViewCount((s.getViewCount() == null ? 0 : s.getViewCount()) + 1);
        strategyMapper.updateById(s);
        return s;
    }

    private Long currentOrZero() {
        try { return CurrentUser.id(); } catch (Exception e) { return 0L; }
    }

    public List<ZzStrategy> pendingAudit() {
        return strategyMapper.selectList(Wrappers.<ZzStrategy>lambdaQuery()
                .eq(ZzStrategy::getAuditStatus, 0).orderByAsc(ZzStrategy::getCreateTime));
    }

    @Transactional
    public void audit(Dtos.AuditRequest req) {
        ZzStrategy s = strategyMapper.selectById(req.getId());
        if (s == null) throw new BizException(ErrorCode.PARAM_INVALID, "攻略不存在");
        boolean pass = req.getPass() != null && req.getPass() == 1;
        s.setAuditStatus(pass ? 1 : 2);
        s.setAuditUserId(CurrentUser.id());
        s.setAuditRemark(req.getReason());
        strategyMapper.updateById(s);
        messageMapper.insert(ZzMessage.builder().userId(s.getAuthorId()).msgType("audit")
                .title(pass ? "攻略审核通过" : "攻略审核驳回")
                .content(pass ? "您的攻略《" + s.getTitle() + "》已通过审核" : "驳回理由：" + req.getReason()).build());
    }

    @Transactional
    public ZzComment comment(Dtos.CommentRequest req) {
        if (req.getParentId() != null && req.getParentId() > 0) {
            ZzComment parent = commentMapper.selectById(req.getParentId());
            if (parent == null || (parent.getParentId() != null && parent.getParentId() > 0)) {
                throw new BizException(ErrorCode.PARAM_INVALID, "评论只支持两级");
            }
        }
        ZzComment c = ZzComment.builder().targetType(req.getTargetType()).targetId(req.getTargetId())
                .userId(CurrentUser.id()).parentId(req.getParentId() == null ? 0L : req.getParentId())
                .content(req.getContent()).auditStatus(1).reportCount(0).build();
        commentMapper.insert(c);
        return c;
    }

    public List<ZzComment> comments(String targetType, Long targetId) {
        return commentMapper.selectList(Wrappers.<ZzComment>lambdaQuery()
                .eq(ZzComment::getTargetType, targetType).eq(ZzComment::getTargetId, targetId)
                .eq(ZzComment::getAuditStatus, 1).orderByAsc(ZzComment::getCreateTime));
    }

    @Transactional
    public void like(Dtos.TargetRequest req) {
        LambdaQueryWrapper<ZzLike> w = Wrappers.<ZzLike>lambdaQuery().eq(ZzLike::getUserId, CurrentUser.id())
                .eq(ZzLike::getTargetType, req.getTargetType()).eq(ZzLike::getTargetId, req.getTargetId());
        ZzLike exists = likeMapper.selectOne(w);
        if (exists != null) { likeMapper.deleteById(exists.getId()); return; }
        likeMapper.insert(ZzLike.builder().userId(CurrentUser.id()).targetType(req.getTargetType())
                .targetId(req.getTargetId()).build());
    }

    @Transactional
    public void favorite(Dtos.TargetRequest req) {
        LambdaQueryWrapper<ZzFavorite> w = Wrappers.<ZzFavorite>lambdaQuery().eq(ZzFavorite::getUserId, CurrentUser.id())
                .eq(ZzFavorite::getTargetType, req.getTargetType()).eq(ZzFavorite::getTargetId, req.getTargetId());
        ZzFavorite exists = favoriteMapper.selectOne(w);
        if (exists != null) { favoriteMapper.deleteById(exists.getId()); return; }
        favoriteMapper.insert(ZzFavorite.builder().userId(CurrentUser.id()).targetType(req.getTargetType())
                .targetId(req.getTargetId()).build());
    }

    public List<ZzFavorite> favorites() {
        return favoriteMapper.selectList(Wrappers.<ZzFavorite>lambdaQuery().eq(ZzFavorite::getUserId, CurrentUser.id())
                .orderByDesc(ZzFavorite::getCreateTime));
    }

    @Transactional
    public void report(Dtos.ReportRequest req) {
        ZzReport r = ZzReport.builder().userId(CurrentUser.id()).targetType(req.getTargetType())
                .targetId(req.getTargetId()).reason(req.getReason()).status(0).build();
        reportMapper.insert(r);
        long count = reportMapper.selectCount(Wrappers.<ZzReport>lambdaQuery()
                .eq(ZzReport::getTargetType, req.getTargetType()).eq(ZzReport::getTargetId, req.getTargetId()));
        if (count >= 3) {
            reportMapper.selectList(Wrappers.<ZzReport>lambdaQuery().eq(ZzReport::getTargetType, req.getTargetType())
                    .eq(ZzReport::getTargetId, req.getTargetId())).forEach(x -> { x.setStatus(1); reportMapper.updateById(x); });
        }
    }

    public List<ZzMessage> messages() {
        return messageMapper.selectList(Wrappers.<ZzMessage>lambdaQuery().eq(ZzMessage::getUserId, CurrentUser.id())
                .orderByDesc(ZzMessage::getCreateTime));
    }
}
