package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.HelpDoc;
import com.easywing.platform.scm.system.mapper.HelpDocMapper;
import com.easywing.platform.scm.system.service.HelpDocService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

/**
 * 帮助文档 服务实现
 * <p>
 * 移植自原 {@code User/DocController}：
 * <ul>
 *   <li>发布/下架：切换 {@code IsPublish}，并记录首次发布时间与最后发布时间
 *       （原字段 {@code PublishDate/PublishDateLast}）</li>
 *   <li>浏览计数：{@code PageView} 自增（原 {@code DocInfo} 展示时累加）</li>
 * </ul>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class HelpDocServiceImpl extends ServiceImpl<HelpDocMapper, HelpDoc> implements HelpDocService {

    @Override
    public void publish(String id, boolean publish) {
        HelpDoc e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "帮助文档不存在: " + id);
        }
        LocalDateTime now = LocalDateTime.now();
        e.setIsPublish(publish);
        if (publish) {
            // 首次发布才写 PublishDate，之后只更新 PublishDateLast（与原字段语义一致）
            if (e.getPublishDate() == null) {
                e.setPublishDate(now);
            }
            e.setPublishDateLast(now);
        }
        updateById(e);
    }

    @Override
    public void recordView(String id) {
        HelpDoc e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "帮助文档不存在: " + id);
        }
        // 用 SQL 自增，避免并发下读-改-写丢计数
        lambdaUpdate()
                .eq(HelpDoc::getId, id)
                .setSql("PageView = IFNULL(PageView, 0) + 1")
                .update();
    }
}
