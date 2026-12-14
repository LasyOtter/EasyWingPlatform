package com.easywing.platform.scm.design.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.design.entity.DevBomHeader;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * DevBomHeaderDTO（API 文档 §13，数据库表 `DS_DevBomHeader`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DevBomHeaderDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** HeadId */
    private String headId;

    /** DsId */
    private String dsId;

    /** BomStatus */
    private String bomStatus;

    /** Category */
    private String category;

    /** ColorId */
    private String colorId;

    /** OrderStatus */
    private String orderStatus;

    /** BillCostOfSd */
    private Double billCostOfSd;

    /** 实体 -> DTO（§13 字段映射） */
    public static DevBomHeaderDTO fromEntity(DevBomHeader e) {
        if (e == null) {
            return null;
        }
        DevBomHeaderDTO d = new DevBomHeaderDTO();
        d.setHeadId(e.getHeadId());
        d.setDsId(e.getDsId());
        d.setBomStatus(e.getBomStatus());
        d.setCategory(e.getCategory());
        d.setColorId(e.getColorId());
        d.setOrderStatus(e.getOrderStatus());
        d.setBillCostOfSd(e.getBillCostOfSd());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
