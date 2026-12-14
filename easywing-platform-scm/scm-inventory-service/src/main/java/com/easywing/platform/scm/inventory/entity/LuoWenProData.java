package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * LuoWenProData 实体
 * <p>
 * 对应表 <code>WARN_LuoWenProData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WARN_LuoWenProData")
public class LuoWenProData extends ScmBaseEntity {

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * LuoWenSendDate
     */
    @TableField("LuoWenSendDate")
    private LocalDateTime luoWenSendDate;

    /**
     * LuoWenCompleteDate
     */
    @TableField("LuoWenCompleteDate")
    private LocalDateTime luoWenCompleteDate;

}

