package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * SampleLoan 实体
 * <p>
 * 对应表 <code>DS_SampleLoan</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleLoan")
public class SampleLoan extends ScmBaseEntity {

    /**
     * SampleId
     */
    @TableField("SampleId")
    private String sampleId;

    /**
     * LoanWarehouseId
     */
    @TableField("LoanWarehouseId")
    private String loanWarehouseId;

    /**
     * LoanUser
     */
    @TableField("LoanUser")
    private String loanUser;

}

