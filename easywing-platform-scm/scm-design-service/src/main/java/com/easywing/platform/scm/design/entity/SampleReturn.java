package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * SampleReturn 实体
 * <p>
 * 对应表 <code>DS_SampleReturn</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleReturn")
public class SampleReturn extends ScmBaseEntity {

    /**
     * SampleId
     */
    @TableField("SampleId")
    private String sampleId;

    /**
     * SampleLoanId
     */
    @TableField("SampleLoanId")
    private String sampleLoanId;

    /**
     * ReturnWarehouseId
     */
    @TableField("ReturnWarehouseId")
    private String returnWarehouseId;

    /**
     * ReturnUser
     */
    @TableField("ReturnUser")
    private String returnUser;

}

