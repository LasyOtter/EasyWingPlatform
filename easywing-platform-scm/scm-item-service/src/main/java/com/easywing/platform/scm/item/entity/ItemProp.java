package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemProp 实体
 * <p>
 * 对应表 <code>DS_ItemProp</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemProp")
public class ItemProp extends ScmBaseEntity {

    /**
     * PropName
     */
    @TableField("PropName")
    private String propName;

    /**
     * PropCode
     */
    @TableField("PropCode")
    private String propCode;

    /**
     * PropNameOfTM
     */
    @TableField("PropNameOfTM")
    private String propNameOfTM;

    /**
     * PropNameOfVIP
     */
    @TableField("PropNameOfVIP")
    private String propNameOfVIP;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * UpdRemark
     */
    @TableField("UpdRemark")
    private String updRemark;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

}

