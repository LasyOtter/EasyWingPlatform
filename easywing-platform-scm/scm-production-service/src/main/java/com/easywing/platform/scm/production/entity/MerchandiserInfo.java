package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * MerchandiserInfo 实体
 * <p>
 * 对应表 <code>PDC_MerchandiserInfo</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_MerchandiserInfo")
public class MerchandiserInfo extends ScmBaseEntity {

    /**
     * PoItemSkcId
     */
    @TableField("PoItemSkcId")
    private String poItemSkcId;

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * DataToFtyDate
     */
    @TableField("DataToFtyDate")
    private LocalDateTime dataToFtyDate;

    /**
     * DataToFtyDate_D
     */
    @TableField("DataToFtyDate_D")
    private LocalDateTime dataToFtyDateD;

    /**
     * DataToFtyDate_U
     */
    @TableField("DataToFtyDate_U")
    private String dataToFtyDateU;

    /**
     * FtyContractSealDate
     */
    @TableField("FtyContractSealDate")
    private LocalDateTime ftyContractSealDate;

    /**
     * FtyContractSealDate_D
     */
    @TableField("FtyContractSealDate_D")
    private LocalDateTime ftyContractSealDateD;

    /**
     * FtyContractSealDate_U
     */
    @TableField("FtyContractSealDate_U")
    private String ftyContractSealDateU;

    /**
     * MtrOrderDate
     */
    @TableField("MtrOrderDate")
    private LocalDateTime mtrOrderDate;

    /**
     * MtrOrderDate_D
     */
    @TableField("MtrOrderDate_D")
    private LocalDateTime mtrOrderDateD;

    /**
     * MtrOrderDate_U
     */
    @TableField("MtrOrderDate_U")
    private String mtrOrderDateU;

    /**
     * MtrToCheckDate
     */
    @TableField("MtrToCheckDate")
    private LocalDateTime mtrToCheckDate;

    /**
     * MtrToCheckDate_D
     */
    @TableField("MtrToCheckDate_D")
    private LocalDateTime mtrToCheckDateD;

    /**
     * MtrToCheckDate_U
     */
    @TableField("MtrToCheckDate_U")
    private String mtrToCheckDateU;

    /**
     * MtrCheckQualityDate
     */
    @TableField("MtrCheckQualityDate")
    private LocalDateTime mtrCheckQualityDate;

    /**
     * MtrCheckQualityDate_D
     */
    @TableField("MtrCheckQualityDate_D")
    private LocalDateTime mtrCheckQualityDateD;

    /**
     * MtrCheckQualityDate_U
     */
    @TableField("MtrCheckQualityDate_U")
    private String mtrCheckQualityDateU;

    /**
     * MtrEstimatedReadyDate
     */
    @TableField("MtrEstimatedReadyDate")
    private LocalDateTime mtrEstimatedReadyDate;

    /**
     * MtrEstimatedReadyDate_D
     */
    @TableField("MtrEstimatedReadyDate_D")
    private LocalDateTime mtrEstimatedReadyDateD;

    /**
     * MtrEstimatedReadyDate_U
     */
    @TableField("MtrEstimatedReadyDate_U")
    private String mtrEstimatedReadyDateU;

    /**
     * MtrActualReadyDate
     */
    @TableField("MtrActualReadyDate")
    private LocalDateTime mtrActualReadyDate;

    /**
     * MtrActualReadyDate_D
     */
    @TableField("MtrActualReadyDate_D")
    private LocalDateTime mtrActualReadyDateD;

    /**
     * MtrActualReadyDate_U
     */
    @TableField("MtrActualReadyDate_U")
    private String mtrActualReadyDateU;

    /**
     * SendSampleDate
     */
    @TableField("SendSampleDate")
    private LocalDateTime sendSampleDate;

    /**
     * SendSampleDate_D
     */
    @TableField("SendSampleDate_D")
    private LocalDateTime sendSampleDateD;

    /**
     * SendSampleDate_U
     */
    @TableField("SendSampleDate_U")
    private String sendSampleDateU;

    /**
     * CutDate
     */
    @TableField("CutDate")
    private LocalDateTime cutDate;

    /**
     * CutDate_D
     */
    @TableField("CutDate_D")
    private LocalDateTime cutDateD;

    /**
     * CutDate_U
     */
    @TableField("CutDate_U")
    private String cutDateU;

    /**
     * TailorDate
     */
    @TableField("TailorDate")
    private LocalDateTime tailorDate;

    /**
     * TailorDate_D
     */
    @TableField("TailorDate_D")
    private LocalDateTime tailorDateD;

    /**
     * TailorDate_U
     */
    @TableField("TailorDate_U")
    private String tailorDateU;

    /**
     * ToSecProcessDate
     */
    @TableField("ToSecProcessDate")
    private LocalDateTime toSecProcessDate;

    /**
     * ToSecProcessDate_D
     */
    @TableField("ToSecProcessDate_D")
    private LocalDateTime toSecProcessDateD;

    /**
     * ToSecProcessDate_U
     */
    @TableField("ToSecProcessDate_U")
    private String toSecProcessDateU;

    /**
     * SecProcessBackDate
     */
    @TableField("SecProcessBackDate")
    private LocalDateTime secProcessBackDate;

    /**
     * SecProcessBackDate_D
     */
    @TableField("SecProcessBackDate_D")
    private LocalDateTime secProcessBackDateD;

    /**
     * SecProcessBackDate_U
     */
    @TableField("SecProcessBackDate_U")
    private String secProcessBackDateU;

    /**
     * EstimatedDeliveryDate
     */
    @TableField("EstimatedDeliveryDate")
    private LocalDateTime estimatedDeliveryDate;

    /**
     * EstimatedDeliveryDate_D
     */
    @TableField("EstimatedDeliveryDate_D")
    private LocalDateTime estimatedDeliveryDateD;

    /**
     * EstimatedDeliveryDate_U
     */
    @TableField("EstimatedDeliveryDate_U")
    private String estimatedDeliveryDateU;

    /**
     * TailDate
     */
    @TableField("TailDate")
    private LocalDateTime tailDate;

    /**
     * TailDate_D
     */
    @TableField("TailDate_D")
    private LocalDateTime tailDateD;

    /**
     * TailDate_U
     */
    @TableField("TailDate_U")
    private String tailDateU;

    /**
     * ExceptionDesc
     */
    @TableField("ExceptionDesc")
    private String exceptionDesc;

    /**
     * ExceptionDesc_D
     */
    @TableField("ExceptionDesc_D")
    private LocalDateTime exceptionDescD;

    /**
     * ExceptionDesc_U
     */
    @TableField("ExceptionDesc_U")
    private String exceptionDescU;

    /**
     * OutVdId
     */
    @TableField("OutVdId")
    private String outVdId;

    /**
     * OutVdId_D
     */
    @TableField("OutVdId_D")
    private LocalDateTime outVdIdD;

    /**
     * OutVdId_U
     */
    @TableField("OutVdId_U")
    private String outVdIdU;

    /**
     * MtrRemark
     */
    @TableField("MtrRemark")
    private String mtrRemark;

    /**
     * MtrRemark_D
     */
    @TableField("MtrRemark_D")
    private LocalDateTime mtrRemarkD;

    /**
     * MtrRemark_U
     */
    @TableField("MtrRemark_U")
    private String mtrRemarkU;

    /**
     * MerchandiserRemark
     */
    @TableField("MerchandiserRemark")
    private String merchandiserRemark;

    /**
     * MerchandiserRemark_D
     */
    @TableField("MerchandiserRemark_D")
    private LocalDateTime merchandiserRemarkD;

    /**
     * MerchandiserRemark_U
     */
    @TableField("MerchandiserRemark_U")
    private String merchandiserRemarkU;

    /**
     * RandomCheckDate
     */
    @TableField("RandomCheckDate")
    private LocalDateTime randomCheckDate;

    /**
     * RandomCheckDate_D
     */
    @TableField("RandomCheckDate_D")
    private LocalDateTime randomCheckDateD;

    /**
     * RandomCheckDate_U
     */
    @TableField("RandomCheckDate_U")
    private String randomCheckDateU;

    /**
     * RandomCheckUser
     */
    @TableField("RandomCheckUser")
    private String randomCheckUser;

    /**
     * RandomCheckUser_D
     */
    @TableField("RandomCheckUser_D")
    private LocalDateTime randomCheckUserD;

    /**
     * RandomCheckUser_U
     */
    @TableField("RandomCheckUser_U")
    private String randomCheckUserU;

    /**
     * RandomCheckResult
     */
    @TableField("RandomCheckResult")
    private String randomCheckResult;

    /**
     * RandomCheckResult_D
     */
    @TableField("RandomCheckResult_D")
    private LocalDateTime randomCheckResultD;

    /**
     * RandomCheckResult_U
     */
    @TableField("RandomCheckResult_U")
    private String randomCheckResultU;

    /**
     * RandomCheckRemark
     */
    @TableField("RandomCheckRemark")
    private String randomCheckRemark;

    /**
     * RandomCheckRemark_D
     */
    @TableField("RandomCheckRemark_D")
    private LocalDateTime randomCheckRemarkD;

    /**
     * RandomCheckRemark_U
     */
    @TableField("RandomCheckRemark_U")
    private String randomCheckRemarkU;

    /**
     * DataAuditDate
     */
    @TableField("DataAuditDate")
    private LocalDateTime dataAuditDate;

    /**
     * DataAuditDate_D
     */
    @TableField("DataAuditDate_D")
    private LocalDateTime dataAuditDateD;

    /**
     * DataAuditDate_U
     */
    @TableField("DataAuditDate_U")
    private String dataAuditDateU;

    /**
     * EstimatedTailorDate
     */
    @TableField("EstimatedTailorDate")
    private LocalDateTime estimatedTailorDate;

    /**
     * EstimatedTailorDate_D
     */
    @TableField("EstimatedTailorDate_D")
    private LocalDateTime estimatedTailorDateD;

    /**
     * EstimatedTailorDate_U
     */
    @TableField("EstimatedTailorDate_U")
    private String estimatedTailorDateU;

    /**
     * EstimatedCutDate
     */
    @TableField("EstimatedCutDate")
    private LocalDateTime estimatedCutDate;

    /**
     * EstimatedCutDate_D
     */
    @TableField("EstimatedCutDate_D")
    private LocalDateTime estimatedCutDateD;

    /**
     * EstimatedCutDate_U
     */
    @TableField("EstimatedCutDate_U")
    private String estimatedCutDateU;

    /**
     * GetProductData
     */
    @TableField("GetProductData")
    private LocalDateTime getProductData;

    /**
     * GetProductData_D
     */
    @TableField("GetProductData_D")
    private LocalDateTime getProductDataD;

    /**
     * GetProductData_U
     */
    @TableField("GetProductData_U")
    private String getProductDataU;

    /**
     * MtrAcceptDate
     */
    @TableField("MtrAcceptDate")
    private LocalDateTime mtrAcceptDate;

    /**
     * MtrAcceptDate_D
     */
    @TableField("MtrAcceptDate_D")
    private LocalDateTime mtrAcceptDateD;

    /**
     * MtrAcceptDate_U
     */
    @TableField("MtrAcceptDate_U")
    private String mtrAcceptDateU;

    /**
     * MtrBadReason
     */
    @TableField("MtrBadReason")
    private String mtrBadReason;

    /**
     * MtrBadReason_U
     */
    @TableField("MtrBadReason_U")
    private String mtrBadReasonU;

    /**
     * MtrBadReason_D
     */
    @TableField("MtrBadReason_D")
    private LocalDateTime mtrBadReasonD;

    /**
     * MtrCheckResult
     */
    @TableField("MtrCheckResult")
    private String mtrCheckResult;

    /**
     * MtrCheckResult_D
     */
    @TableField("MtrCheckResult_D")
    private LocalDateTime mtrCheckResultD;

    /**
     * MtrCheckResult_U
     */
    @TableField("MtrCheckResult_U")
    private String mtrCheckResultU;

    /**
     * ProduceSchedule
     */
    @TableField("ProduceSchedule")
    private String produceSchedule;

    /**
     * ProduceSchedule_U
     */
    @TableField("ProduceSchedule_U")
    private String produceScheduleU;

    /**
     * ProduceSchedule_D
     */
    @TableField("ProduceSchedule_D")
    private LocalDateTime produceScheduleD;

    /**
     * RequireReturnDate
     */
    @TableField("RequireReturnDate")
    private LocalDateTime requireReturnDate;

    /**
     * RequireReturnDate_U
     */
    @TableField("RequireReturnDate_U")
    private String requireReturnDateU;

    /**
     * RequireReturnDate_D
     */
    @TableField("RequireReturnDate_D")
    private LocalDateTime requireReturnDateD;

}

