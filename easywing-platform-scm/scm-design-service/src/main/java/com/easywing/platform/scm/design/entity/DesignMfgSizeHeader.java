package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * DesignMfgSizeHeader 实体
 * <p>
 * 对应表 <code>DS_DesignMfgSizeHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignMfgSizeHeader")
public class DesignMfgSizeHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * GyfjtFilePath
     */
    @TableField("GyfjtFilePath")
    private String gyfjtFilePath;

    /**
     * CrbFilePath
     */
    @TableField("CrbFilePath")
    private String crbFilePath;

}

