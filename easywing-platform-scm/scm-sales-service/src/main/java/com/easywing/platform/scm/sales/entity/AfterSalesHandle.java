package com.easywing.platform.scm.sales.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 售后处理 实体
 * <p>
 * 对应表 <code>AfterSalesHandle</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("AfterSalesHandle")
public class AfterSalesHandle extends ScmBaseEntity {

    /**
     * AfterSalesId
     */
    @TableField("AfterSalesId")
    private String afterSalesId;

    /**
     * HandleContent
     */
    @TableField("HandleContent")
    private String handleContent;

    /**
     * HandleUserId
     */
    @TableField("HandleUserId")
    private String handleUserId;

    /**
     * HandleTime
     */
    @TableField("HandleTime")
    private LocalDateTime handleTime;

}

