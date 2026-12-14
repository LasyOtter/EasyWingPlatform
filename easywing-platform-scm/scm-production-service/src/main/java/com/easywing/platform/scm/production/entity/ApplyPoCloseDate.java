package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * ApplyPoCloseDate 实体
 * <p>
 * 对应表 <code>PDC_ApplyPoCloseDate</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_ApplyPoCloseDate")
public class ApplyPoCloseDate extends ScmBaseEntity {

    /**
     * PoProductHeadId
     */
    @TableField("PoProductHeadId")
    private String poProductHeadId;

    /**
     * ApplyCloseDate
     */
    @TableField("ApplyCloseDate")
    private LocalDateTime applyCloseDate;

}

