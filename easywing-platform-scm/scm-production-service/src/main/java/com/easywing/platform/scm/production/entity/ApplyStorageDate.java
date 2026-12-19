package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ApplyStorageDate 实体
 * <p>
 * 对应表 <code>PDC_ApplyStorageDate</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_ApplyStorageDate")
public class ApplyStorageDate extends ScmBaseEntity {

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * ApplyStorageDate
     */
    @TableField("ApplyStorageDate")
    private LocalDateTime applyStorageDate;
}
