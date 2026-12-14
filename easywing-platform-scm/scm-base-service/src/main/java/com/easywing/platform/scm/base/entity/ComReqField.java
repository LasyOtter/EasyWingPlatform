package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ComReqField 实体
 * <p>
 * 对应表 <code>BASE_ComReqField</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_ComReqField")
public class ComReqField extends ScmBaseEntity {

    /**
     * CategoryName
     */
    @TableField("CategoryName")
    private String categoryName;

    /**
     * CategoryCode
     */
    @TableField("CategoryCode")
    private String categoryCode;

    /**
     * FieldName
     */
    @TableField("FieldName")
    private String fieldName;

    /**
     * FieldDesc
     */
    @TableField("FieldDesc")
    private String fieldDesc;

    /**
     * FieldFormName
     */
    @TableField("FieldFormName")
    private String fieldFormName;

    /**
     * IsReq
     */
    @TableField("IsReq")
    private Boolean isReq;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

}

