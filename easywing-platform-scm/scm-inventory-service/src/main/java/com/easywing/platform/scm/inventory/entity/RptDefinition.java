package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报表定义 实体
 * <p>
 * 将原系统 40 个 RPT 控制器里「内联 SQL + 查询条件 + 列」的硬编码模式，
 * 抽象为可配置的报表定义：{@code SqlText} 用命名参数 {@code :name}，
 * {@code ParamSchema} 描述查询条件，{@code ColumnSchema} 描述列与汇总规则。
 * <p>
 * 这样做的原因：原系统报表 SQL 依赖 14 个已丢失的自定义函数（`F_BASE_ColorInfo` 等）
 * 与 8 个已丢失的视图（`V_RPT_*`），无法直接搬 SQL；
 * 抽象成定义后，每个报表只需重写 SQL 本身，查询/分页/导出/汇总由引擎统一承担。
 *
 * 对应表 <code>Rpt_Definition</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Rpt_Definition")
public class RptDefinition extends ScmAuditBase {

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 报表编码（唯一），用于接口定位与前端路由
     */
    @TableField("DefCode")
    private String defCode;

    /**
     * 报表名称（沿用原系统菜单名）
     */
    @TableField("DefName")
    private String defName;

    /**
     * 所属域：design/production/material/purchase/finance/cost/warn/stock
     */
    @TableField("DomainCode")
    private String domainCode;

    /**
     * 原系统菜单 URL，用于追溯与核对
     */
    @TableField("SourceMenuUrl")
    private String sourceMenuUrl;

    /**
     * 查询 SQL（SELECT，参数写作 :name）
     */
    @TableField("SqlText")
    private String sqlText;

    /**
     * 参数定义 JSON
     */
    @TableField("ParamSchema")
    private String paramSchema;

    /**
     * 列定义 JSON
     */
    @TableField("ColumnSchema")
    private String columnSchema;

    /**
     * 默认排序，如 {@code CreateDate DESC}
     */
    @TableField("DefaultSort")
    private String defaultSort;

    /**
     * 是否支持导出
     */
    @TableField("SupportExport")
    private Boolean supportExport;

    /**
     * 是否启用
     */
    @TableField("Enabled")
    private Boolean enabled;
}
