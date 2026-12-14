package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.DesignCollaboration;

import java.util.List;

/**
 * 设计协同 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface DesignCollaborationService extends IService<DesignCollaboration> {

    /** 某设计档案的协同动态（时间倒序） */
    List<DesignCollaboration> listByDsId(String dsId);

    /**
     * 回复评论（ReplyToId 必填且须与父评论同设计）
     *
     * @return 新回复记录
     */
    DesignCollaboration reply(String parentId, String memberCode, String memberName,
                              String content, String mentionUser);

    /** 标记已读 */
    void markRead(String id);
}
