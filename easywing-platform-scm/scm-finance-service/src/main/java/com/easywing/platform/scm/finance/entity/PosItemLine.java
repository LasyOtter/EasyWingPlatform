package com.easywing.platform.scm.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * PosItemLine 实体
 * <p>
 * 对应表 <code>LOG_PosItemLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("LOG_PosItemLine")
public class PosItemLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * ItemSpu
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * ColorCode
     */
    @TableField("ColorCode")
    private String colorCode;

    /**
     * ColorName
     */
    @TableField("ColorName")
    private String colorName;

    /**
     * IsDelete
     */
    @TableField("IsDelete")
    private Boolean isDelete;

}

