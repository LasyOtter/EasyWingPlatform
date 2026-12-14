package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * DesignMfgTplHeader 实体
 * <p>
 * 对应表 <code>DS_DesignMfgTplHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignMfgTplHeader")
public class DesignMfgTplHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * Name
     */
    @TableField("Name")
    private String name;

    /**
     * Code
     */
    @TableField("Code")
    private String code;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * CutTechRequire
     */
    @TableField("CutTechRequire")
    private String cutTechRequire;

    /**
     * SecProcessRequire
     */
    @TableField("SecProcessRequire")
    private String secProcessRequire;

    /**
     * TailorRequire
     */
    @TableField("TailorRequire")
    private String tailorRequire;

    /**
     * TailAndPackRequire
     */
    @TableField("TailAndPackRequire")
    private String tailAndPackRequire;

    /**
     * TechRiskRemark
     */
    @TableField("TechRiskRemark")
    private String techRiskRemark;

    /**
     * ItemTechTplId
     */
    @TableField("ItemTechTplId")
    private String itemTechTplId;

}

