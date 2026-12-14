package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * ReportTemplate 实体
 * <p>报表模板（扩展需求 8）。字段配置完整方可启用；停用时关联定时任务同步暂停。
 *
 * 对应表 <code>Rpt_Template</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Rpt_Template")
public class ReportTemplate extends ScmBaseEntity {

    /**
     * 模板编码（自动生成，唯一）
     */
    @TableField("TemplateCode")
    private String templateCode;

    /**
     * 模板名称（唯一校验）
     */
    @TableField("TemplateName")
    private String templateName;

    /**
     * 报表类型
     */
    @TableField("ReportType")
    private String reportType;

    /**
     * 数据源（inventory-summary/inventory-detail）
     */
    @TableField("DataSource")
    private String dataSource;

    /**
     * 字段配置 JSON：字段/别名/排序/格式
     */
    @TableField("FieldConfig")
    private String fieldConfig;

    /**
     * 状态：DRAFT/ENABLED/DISABLED
     */
    @TableField("Status")
    private String status;

}
