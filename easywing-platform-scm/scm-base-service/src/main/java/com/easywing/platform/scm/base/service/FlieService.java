package com.easywing.platform.scm.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.base.entity.Flie;

import java.util.List;

/**
 * Flie 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface FlieService extends IService<Flie> {

    /** 未删除文件列表（按业务对象可选过滤，时间倒序） */
    List<Flie> listActive(String sourceId, String sourceTable);

    /**
     * 上传登记（Task 31）：类型白名单 + 大小上限 + 业务关联必填；
     * 同名同源文件自动生成新版本（Att2 存版本号）。
     */
    Flie upload(Flie entity);

    /** 逻辑删除（IsDeleted=1，二次确认由前端负责） */
    void deleteLogically(String id);

    /** 版本历史（同名同源全部版本，含已删） */
    List<Flie> versions(String id);
}
