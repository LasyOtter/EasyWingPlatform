package com.easywing.platform.scm.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.base.entity.ComDataHeader;

import java.util.List;
import java.util.Map;

/**
 * 通用数据字典 服务接口（Task 8 数据字典，主从维护）
 * <p>
 * 表 `BASE_ComDataHeader` 为单表结构，通过 `HeadCode` 区分主从：
 * <ul>
 *   <li>字典类型（头）：`Code` 即该字典的唯一编码；</li>
 *   <li>字典明细（行）：`HeadCode` 引用所属类型的 `Code`。</li>
 * </ul>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ComDataHeaderService extends IService<ComDataHeader> {

    /** 字典类型列表（头，按排序值） */
    List<Map<String, Object>> listTypes();

    /** 某字典类型下的明细（按 HeadCode 匹配，按排序值） */
    List<ComDataHeader> listItems(String headCode);

    /** 新建字典类型：编码必填且唯一 */
    ComDataHeader createType(ComDataHeader entity);

    /** 更新字典类型：编码唯一（排除自身） */
    ComDataHeader updateType(String id, ComDataHeader entity);

    /** 删除字典类型：仍存在明细时拒绝 */
    void deleteType(String id);

    /** 新建/更新明细：HeadCode 必须指向已存在的字典类型 */
    ComDataHeader saveItem(String headCode, ComDataHeader entity);

    /** 删除明细 */
    void deleteItem(String id);

    /** 合计明细数（用于列表展示） */
    long countItems(String headCode);
}
