package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 导入日志 实体
 * <p>
 * 对应共享表 <code>SYS_ExcelImportLog</code>（九服务物理共享库）。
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

    @TableField("UserId")
    private Integer userId;

    @TableField("UserName")
    private String userName;

    @TableField("ImportType")
    private String importType;

    @TableField("ImportName")
    private String importName;

    @TableField("ImportQty")
    private Integer importQty;

    @TableField("ModifyCount")
    private Integer modifyCount;

    @TableField("IgnoreCount")
    private Integer ignoreCount;

    @TableField("Result")
    private String result;

    @TableField("IsSuccess")
    private Boolean isSuccess;

    @TableField("FileName")
    private String fileName;

    @TableField("FilePath")
    private String filePath;

    @TableField("CreatedOn")
    private LocalDateTime createdOn;
}
