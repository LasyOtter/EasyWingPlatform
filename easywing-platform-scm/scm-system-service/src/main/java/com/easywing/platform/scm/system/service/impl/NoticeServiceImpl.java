package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.Notice;
import com.easywing.platform.scm.system.entity.NoticeViewLog;
import com.easywing.platform.scm.system.mapper.NoticeMapper;
import com.easywing.platform.scm.system.service.NoticeService;
import com.easywing.platform.scm.system.service.NoticeViewLogService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 消息通知 服务实现（Task 89 消息通知 + Task 83 采购消息）
 * <p>
 * 发布/撤回/已读（NoticeViewLog 防重复）+ 浏览量统计；已发布通知不可编辑。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    private final NoticeViewLogService viewLogService;

    public NoticeServiceImpl(NoticeViewLogService viewLogService) {
        this.viewLogService = viewLogService;
    }

    @Override
    public boolean save(Notice e) {
        if (!StringUtils.hasText(e.getNoticeTitle())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "通知标题必填");
        }
        if (!StringUtils.hasText(e.getNoticeContent())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "通知内容必填");
        }
        if (e.getIsPublish() == null) {
            e.setIsPublish(false);
        }
        if (e.getPageview() == null) {
            e.setPageview(0);
        }
        return super.save(e);
    }

    @Override
    public boolean updateById(Notice e) {
        if (!StringUtils.hasText(e.getNoticeTitle())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "通知标题必填");
        }
        if (!StringUtils.hasText(e.getNoticeContent())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "通知内容必填");
        }
        Notice exist = getById(e.getId());
        if (exist != null && Boolean.TRUE.equals(exist.getIsPublish())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已发布通知不可编辑，请先撤回");
        }
        return super.updateById(e);
    }

    @Override
    public void publish(Integer id, String user) {
        Notice exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "通知不存在: " + id);
        }
        if (Boolean.TRUE.equals(exist.getIsPublish())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "通知已发布，无需重复发布");
        }
        LocalDateTime now = LocalDateTime.now();
        lambdaUpdate()
                .eq(Notice::getId, id)
                .set(Notice::getIsPublish, true)
                .set(Notice::getPublishDate, now)
                .set(Notice::getPublishBy, StringUtils.hasText(user) ? user : "system")
                .set(Notice::getPublishDateLast, now)
                .set(Notice::getPublishByLast, StringUtils.hasText(user) ? user : "system")
                .update();
    }

    @Override
    public void recall(Integer id) {
        Notice exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "通知不存在: " + id);
        }
        if (!Boolean.TRUE.equals(exist.getIsPublish())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "通知未发布，无法撤回");
        }
        lambdaUpdate().eq(Notice::getId, id).set(Notice::getIsPublish, false).update();
    }

    @Override
    public void read(Integer id, String user) {
        Notice exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "通知不存在: " + id);
        }
        String reader = StringUtils.hasText(user) ? user : "anonymous";
        boolean logged = viewLogService
                .lambdaQuery()
                .eq(NoticeViewLog::getNoticeId, id)
                .eq(NoticeViewLog::getCreateBy, reader)
                .exists();
        if (!logged) {
            NoticeViewLog log = new NoticeViewLog();
            log.setNoticeId(id);
            log.setCreateBy(reader);
            log.setCreateDate(LocalDateTime.now());
            viewLogService.save(log);
            lambdaUpdate()
                    .eq(Notice::getId, id)
                    .setSql("Pageview = Pageview + 1")
                    .update();
        }
    }

    @Override
    public void batchRead(List<Integer> ids, String user) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "通知ID列表必填");
        }
        for (Integer id : ids) {
            read(id, user);
        }
    }
}
