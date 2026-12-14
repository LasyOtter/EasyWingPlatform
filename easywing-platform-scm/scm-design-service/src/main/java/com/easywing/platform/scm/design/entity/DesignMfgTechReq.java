package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * DesignMfgTechReq 实体
 * <p>
 * 对应表 <code>DS_DesignMfgTechReq</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignMfgTechReq")
public class DesignMfgTechReq extends ScmBaseEntity {

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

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
     * ItemTechTplId
     */
    @TableField("ItemTechTplId")
    private String itemTechTplId;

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

}

