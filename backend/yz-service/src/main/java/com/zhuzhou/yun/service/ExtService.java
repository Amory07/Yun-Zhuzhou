package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhuzhou.yun.common.BizException;
import com.zhuzhou.yun.common.ErrorCode;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 用户确认纳入的补充模块：客服FAQ、活动公告、便民、投诉、打卡分享、问答、发票、套餐、会员等级。 */
@Service
@RequiredArgsConstructor
public class ExtService {
    private final ZzFaqMapper faqMapper;
    private final ZzEventMapper eventMapper;
    private final ZzNoticeMapper noticeMapper;
    private final ZzConvenienceMapper convenienceMapper;
    private final ZzComplaintMapper complaintMapper;
    private final ZzCheckInMapper checkInMapper;
    private final ZzShareMapper shareMapper;
    private final ZzSearchHistoryMapper historyMapper;
    private final ZzQuestionMapper questionMapper;
    private final ZzInvoiceMapper invoiceMapper;
    private final ZzBundleMapper bundleMapper;
    private final ZzMemberLevelMapper levelMapper;
    private final ZzCouponMapper couponMapper;

    public List<ZzFaq> faqs() {
        return faqMapper.selectList(Wrappers.<ZzFaq>lambdaQuery().eq(ZzFaq::getStatus, 1)
                .orderByDesc(ZzFaq::getHitCount));
    }

    public ZzFaq askFaq(String question) {
        String kw = question == null ? "" : question.trim();
        ZzFaq hit = faqMapper.selectList(Wrappers.<ZzFaq>lambdaQuery().eq(ZzFaq::getStatus, 1))
                .stream().filter(f -> kw.contains(f.getQuestion()) ||
                        (f.getKeywords() != null && f.getKeywords().contains(kw))).findFirst().orElse(null);
        if (hit != null) {
            hit.setHitCount((hit.getHitCount() == null ? 0 : hit.getHitCount()) + 1);
            faqMapper.updateById(hit);
        }
        return hit;
    }

    public void saveFaq(Dtos.FaqRequest req) {
        faqMapper.insert(ZzFaq.builder().question(req.getQuestion()).answer(req.getAnswer())
                .category(req.getCategory()).keywords(req.getKeywords()).hitCount(0).status(1).build());
    }

    public void deleteFaq(Long id) { faqMapper.deleteById(id); }

    public List<ZzEvent> events() {
        return eventMapper.selectList(Wrappers.<ZzEvent>lambdaQuery().eq(ZzEvent::getStatus, 1)
                .ge(ZzEvent::getEndTime, LocalDateTime.now()).orderByAsc(ZzEvent::getStartTime));
    }

    public void saveEvent(Dtos.EventRequest req) {
        eventMapper.insert(ZzEvent.builder().eventName(req.getEventName()).spotId(req.getSpotId())
                .startTime(LocalDateTime.parse(req.getStartTime())).endTime(LocalDateTime.parse(req.getEndTime()))
                .place(req.getPlace()).intro(req.getIntro()).status(1).build());
    }

    public List<ZzNotice> notices(Long spotId) {
        return noticeMapper.selectList(Wrappers.<ZzNotice>lambdaQuery().eq(ZzNotice::getStatus, 1)
                .and(w -> w.isNull(spotId == null, ZzNotice::getSpotId).eq(spotId != null, ZzNotice::getSpotId, spotId))
                .orderByDesc(ZzNotice::getTopFlag, ZzNotice::getCreateTime));
    }

    public void saveNotice(Dtos.NoticeRequest req) {
        noticeMapper.insert(ZzNotice.builder().title(req.getTitle()).spotId(req.getSpotId())
                .content(req.getContent()).topFlag(req.getTopFlag() == null ? 0 : req.getTopFlag()).status(1).build());
    }

    public List<ZzConvenience> convenience(Long spotId) {
        return convenienceMapper.selectList(Wrappers.<ZzConvenience>lambdaQuery()
                .eq(ZzConvenience::getSpotId, spotId));
    }

    public void saveConvenience(ZzConvenience c) { convenienceMapper.insert(c); }

    public List<ZzComplaint> complaints() {
        return complaintMapper.selectList(Wrappers.<ZzComplaint>lambdaQuery().orderByDesc(ZzComplaint::getCreateTime));
    }

    @Transactional
    public void submitComplaint(Dtos.ComplaintRequest req) {
        complaintMapper.insert(ZzComplaint.builder().userId(CurrentUser.id())
                .complaintType(req.getComplaintType()).content(req.getContent()).status(0).build());
    }

    public void handleComplaint(Long id, Integer status, String reply) {
        ZzComplaint c = complaintMapper.selectById(id);
        if (c == null) throw new BizException(ErrorCode.PARAM_INVALID, "工单不存在");
        c.setStatus(status); c.setReply(reply); c.setHandleUserId(CurrentUser.id());
        complaintMapper.updateById(c);
    }

    @Transactional
    public ZzCheckIn checkIn(Long spotId) {
        ZzCheckIn exist = checkInMapper.selectOne(Wrappers.<ZzCheckIn>lambdaQuery()
                .eq(ZzCheckIn::getUserId, CurrentUser.id()).eq(ZzCheckIn::getSpotId, spotId)
                .eq(ZzCheckIn::getCheckinDate, LocalDate.now()));
        if (exist != null) return exist;
        ZzCheckIn c = ZzCheckIn.builder().userId(CurrentUser.id()).spotId(spotId)
                .checkinDate(LocalDate.now()).build();
        checkInMapper.insert(c);
        return c;
    }

    public List<ZzCheckIn> checkIns() {
        return checkInMapper.selectList(Wrappers.<ZzCheckIn>lambdaQuery().eq(ZzCheckIn::getUserId, CurrentUser.id())
                .orderByDesc(ZzCheckIn::getCheckinDate));
    }

    public void share(String targetType, Long targetId) {
        shareMapper.insert(ZzShare.builder().userId(CurrentUser.id()).targetType(targetType)
                .targetId(targetId).posterUrl("/poster/" + targetType + "/" + targetId).build());
    }

    public List<ZzSearchHistory> searchHistory() {
        return historyMapper.selectList(Wrappers.<ZzSearchHistory>lambdaQuery()
                .eq(ZzSearchHistory::getUserId, CurrentUser.id()).orderByDesc(ZzSearchHistory::getCreateTime));
    }

    public List<ZzQuestion> questions(Long spotId) {
        return questionMapper.selectList(Wrappers.<ZzQuestion>lambdaQuery().eq(ZzQuestion::getSpotId, spotId)
                .orderByDesc(ZzQuestion::getCreateTime));
    }

    public void ask(Dtos.QuestionRequest req) {
        questionMapper.insert(ZzQuestion.builder().spotId(req.getSpotId()).userId(CurrentUser.id())
                .question(req.getQuestion()).status(0).build());
    }

    public void answer(Long id, String answer) {
        ZzQuestion q = questionMapper.selectById(id);
        if (q == null) throw new BizException(ErrorCode.PARAM_INVALID, "问题不存在");
        q.setAnswer(answer); q.setAnswerUserId(CurrentUser.id()); q.setStatus(1);
        questionMapper.updateById(q);
    }

    public List<ZzInvoice> invoices() {
        return invoiceMapper.selectList(Wrappers.<ZzInvoice>lambdaQuery().eq(ZzInvoice::getUserId, CurrentUser.id()));
    }

    public void applyInvoice(Dtos.InvoiceRequest req) {
        invoiceMapper.insert(ZzInvoice.builder().userId(CurrentUser.id()).orderId(req.getOrderId())
                .invoiceTitle(req.getInvoiceTitle()).taxNo(req.getTaxNo()).email(req.getEmail()).status(0).build());
    }

    public List<ZzBundle> bundles() {
        return bundleMapper.selectList(Wrappers.<ZzBundle>lambdaQuery().eq(ZzBundle::getStatus, 1));
    }

    public void saveBundle(Dtos.BundleRequest req) {
        bundleMapper.insert(ZzBundle.builder().bundleName(req.getBundleName()).spotIds(req.getSpotIds())
                .price(req.getPrice()).originalPrice(req.getOriginalPrice())
                .validDays(req.getValidDays() == null ? 30 : req.getValidDays()).status(1).build());
    }

    public List<ZzCoupon> availableCoupons() {
        return couponMapper.selectList(Wrappers.<ZzCoupon>lambdaQuery()
                .eq(ZzCoupon::getStatus, 1).gt(ZzCoupon::getRemainStock, 0)
                .ge(ZzCoupon::getEndTime, java.time.LocalDateTime.now()));
    }

    public List<ZzMemberLevel> memberLevels() {
        return levelMapper.selectList(Wrappers.<ZzMemberLevel>lambdaQuery().orderByAsc(ZzMemberLevel::getLevel));
    }
}
