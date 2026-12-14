package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ComDataHeader 实体
 * <p>
 * 对应表 <code>BASE_ComDataHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_ComDataHeader")
public class ComDataHeader extends ScmAuditBase {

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
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

    /**
     * AttVal1
     */
    @TableField("AttVal1")
    private String attVal1;

    /**
     * AttVal2
     */
    @TableField("AttVal2")
    private String attVal2;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * LineId
     */
    @TableField("LineId")
    private String lineId;

    /**
     * HeadCode
     */
    @TableField("HeadCode")
    private String headCode;

    /**
     * TaoName
     */
    @TableField("TaoName")
    private String taoName;

    /**
     * VipName
     */
    @TableField("VipName")
    private String vipName;

    /**
     * BrandId
     */
    @TableField("BrandId")
    private Integer brandId;

    /**
     * IamgePath
     */
    @TableField("IamgePath")
    private String iamgePath;

    /**
     * QueryKeyword
     */
    @TableField("QueryKeyword")
    private String queryKeyword;

}

