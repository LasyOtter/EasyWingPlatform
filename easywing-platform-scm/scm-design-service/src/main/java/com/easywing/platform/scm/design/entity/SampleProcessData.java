package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleProcessData 实体
 * <p>
 * 对应表 <code>DS_SampleProcessData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleProcessData")
public class SampleProcessData extends ScmBaseEntity {

    /**
     * SampleOrderId
     */
    @TableField("SampleOrderId")
    private String sampleOrderId;

    /**
     * ReceiveLayoutDate
     */
    @TableField("ReceiveLayoutDate")
    private LocalDateTime receiveLayoutDate;

    /**
     * PaperDownDate
     */
    @TableField("PaperDownDate")
    private LocalDateTime paperDownDate;

    /**
     * PaperUser
     */
    @TableField("PaperUser")
    private String paperUser;

    /**
     * PaperCategory
     */
    @TableField("PaperCategory")
    private String paperCategory;

    /**
     * PaperNum
     */
    @TableField("PaperNum")
    private Integer paperNum;

    /**
     * PaparCoefficient
     */
    @TableField("PaparCoefficient")
    private Double paparCoefficient;

    /**
     * PaperCompleteDate
     */
    @TableField("PaperCompleteDate")
    private LocalDateTime paperCompleteDate;

    /**
     * PaperRemark
     */
    @TableField("PaperRemark")
    private String paperRemark;

    /**
     * CutCompleteDate
     */
    @TableField("CutCompleteDate")
    private LocalDateTime cutCompleteDate;

    /**
     * CutUser
     */
    @TableField("CutUser")
    private String cutUser;

    /**
     * CutNum
     */
    @TableField("CutNum")
    private Integer cutNum;

    /**
     * TailorCompleteDate
     */
    @TableField("TailorCompleteDate")
    private LocalDateTime tailorCompleteDate;

    /**
     * TailorNum
     */
    @TableField("TailorNum")
    private Integer tailorNum;

    /**
     * TailorUser
     */
    @TableField("TailorUser")
    private String tailorUser;

    /**
     * CheckPriceCompleteDate
     */
    @TableField("CheckPriceCompleteDate")
    private LocalDateTime checkPriceCompleteDate;

}

