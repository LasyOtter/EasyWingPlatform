package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.ProcessCost;

import java.util.List;

/**
 * 工艺成本 服务接口
 * <p>
 * 原系统三套成本（加工费成本 / 二次工艺成本 / ODM成本）同一张表
 * {@code CST_ProcessCost}，本服务统一承载，以 {@code Category} 区分。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ProcessCostService extends IService<ProcessCost> {

    /** 成本类别：生产加工（费用代码字母 P） */
    String CAT_PRODUCTION = "生产加工";

    /** 成本类别：二次加工（费用代码字母 E） */
    String CAT_SECONDARY = "二次加工";

    /** 成本类别：ODM成本（费用代码字母 M） */
    String CAT_ODM = "ODM成本";

    /**
     * 按颜色批量新增（原 C2/C3 的 {@code _Add}：遍历颜色逐条插入，单事务）。
     *
     * @param tpl       模板行（costUnit/useNum/price 等共用字段，可为空对象）
     * @param colorIds  颜色ID列表（至少一个）
     * @return 实际新增行数
     */
    int saveBatchByColors(ProcessCost tpl, List<String> colorIds);
}
