package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.entity.DesignVersion;

/**
 * 设计管理 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface DesignService extends IService<Design> {

    /** 发布：DRAFT -> PUBLISHED */
    void publish(String id);

    /** 取消发布：PUBLISHED -> DRAFT */
    void unpublish(String id);

    /** 归档：-> ARCHIVED（归档原因必填） */
    void archive(String id, String reason);

    /** 恢复归档：ARCHIVED -> DRAFT */
    void restore(String id);

    /** 创建新版本快照（变更说明必填），返回新版本 */
    DesignVersion createVersion(String id, String changeDesc, String changeBy);

    /** 版本快照还原为设计对象 */
    Design getVersionSnapshot(String versionId);

    /** 回滚到历史版本（原历史版本成为当前生效版本） */
    void rollback(String id, String versionId);

    /** 修改级别（原 DesignSELevelEdit._Edit）：仅 StyleType2/3、SELevel、BandId，归档不可改 */
    void editLevel(String id, String styleType2, String styleType3, String sELevel, String bandId);
}
