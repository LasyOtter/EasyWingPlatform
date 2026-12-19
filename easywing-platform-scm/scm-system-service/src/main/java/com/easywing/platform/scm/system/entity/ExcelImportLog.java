package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ExcelImportLog 实体
 * <p>
 * 对应表 <code>SYS_ExcelImportLog</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_ExcelImportLog")
public class ExcelImportLog implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;

    /**
     * UserId
     */
    @TableField("UserId")
    private Integer userId;

    /**
     * UserName
     */
    @TableField("UserName")
    private String userName;

    /**
     * ImportType
     */
    @TableField("ImportType")
    private String importType;

    /**
     * ImportName
     */
    @TableField("ImportName")
    private String importName;

    /**
     * ImportQty
     */
    @TableField("ImportQty")
    private Integer importQty;

    /**
     * ModifyCount
     */
    @TableField("ModifyCount")
    private Integer modifyCount;

    /**
     * IgnoreCount
     */
    @TableField("IgnoreCount")
    private Integer ignoreCount;

    /**
     * Result
     */
    @TableField("Result")
    private String result;

    /**
     * IsSuccess
     */
    @TableField("IsSuccess")
    private Boolean isSuccess;

    /**
     * FileName
     */
    @TableField("FileName")
    private String fileName;

    /**
     * FilePath
     */
    @TableField("FilePath")
    private String filePath;

    /**
     * CreatedOn
     */
    @TableField("CreatedOn")
    private LocalDateTime createdOn;
}
