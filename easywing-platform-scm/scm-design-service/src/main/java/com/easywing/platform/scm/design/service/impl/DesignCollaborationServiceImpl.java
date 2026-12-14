package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.client.SystemNoticeClient;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.entity.DesignCollaboration;
import com.easywing.platform.scm.design.mapper.DesignCollaborationMapper;
import com.easywing.platform.scm.design.mapper.DesignMapper;
import com.easywing.platform.scm.design.service.DesignCollaborationService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 设计协同 服务实现（Task 30）
 * <p>
 * 评论/回复/@提及 校验与已读标记；@成员触发系统服务站内通知（降级不阻断）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignCollaborationServiceImpl
        extends ServiceImpl<DesignCollaborationMapper, DesignCollaboration>
        implements DesignCollaborationService {

    private final DesignMapper designMapper;
    private final SystemNoticeClient noticeClient;

    public DesignCollaborationServiceImpl(DesignMapper designMapper,
                                          SystemNoticeClient noticeClient) {
        this.designMapper = designMapper;
        this.noticeClient = noticeClient;
    }

    @Override
    public List<DesignCollaboration> listByDsId(String dsId) {
        if (!StringUtils.hasText(dsId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计档案(DsId)必填");
        }
        return list(new LambdaQueryWrapper<DesignCollaboration>()
                .eq(DesignCollaboration::getDsId, dsId)
                .orderByDesc(DesignCollaboration::getCreateDate));
    }

    @Override
    public boolean save(DesignCollaboration entity) {
        if (!StringUtils.hasText(entity.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计档案(DsId)必填");
        }
        if (!StringUtils.hasText(entity.getContent())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "评论内容必填");
        }
        if (entity.getIsRead() == null) {
            entity.setIsRead(false);
        }
        boolean saved = super.save(entity);
        notifyMention(entity);
        return saved;
    }

    @Override
    public DesignCollaboration reply(String parentId, String memberCode, String memberName,
                                     String content, String mentionUser) {
        if (!StringUtils.hasText(parentId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "被回复评论(ReplyToId)必填");
        }
        if (!StringUtils.hasText(content)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "回复内容必填");
        }
        DesignCollaboration parent = getById(parentId);
        if (parent == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "被回复评论不存在: " + parentId);
        }
        DesignCollaboration reply = new DesignCollaboration();
        reply.setDsId(parent.getDsId());
        reply.setReplyToId(parentId);
        reply.setMemberCode(memberCode);
        reply.setMemberName(memberName);
        reply.setContent(content);
        reply.setMentionUser(mentionUser);
        reply.setIsRead(false);
        save(reply);
        return reply;
    }

    @Override
    public void markRead(String id) {
        DesignCollaboration exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "协同评论不存在: " + id);
        }
        lambdaUpdate().eq(DesignCollaboration::getId, id)
                .set(DesignCollaboration::getIsRead, true)
                .update();
    }

    /** @成员触发站内通知（失败降级，不阻断协同主流程） */
    private void notifyMention(DesignCollaboration entity) {
        if (!StringUtils.hasText(entity.getMentionUser())) {
            return;
        }
        String designCode = entity.getDsId();
        Design design = designMapper.selectById(entity.getDsId());
        if (design != null && StringUtils.hasText(design.getDesignCode())) {
            designCode = design.getDesignCode();
        }
        String brief = entity.getContent().length() > 50
                ? entity.getContent().substring(0, 50) + "..."
                : entity.getContent();
        try {
            Result<Object> created = noticeClient.create(Map.of(
                    "noticeTitle", "设计协同@提醒",
                    "noticeContent", "您在设计[" + designCode + "]的协同讨论中被@提及："
                            + brief + "（成员 " + entity.getMentionUser() + "）",
                    "publishBy", entity.getMemberCode() == null ? "system" : entity.getMemberCode()));
            if (created != null && created.isSuccess()
                    && created.getData() instanceof Map<?, ?> data
                    && data.get("id") != null) {
                noticeClient.publish(data.get("id"));
            }
        } catch (Exception ignored) {
            // 通知服务不可用时降级：仅落协同记录，不阻断评论
        }
    }
}
