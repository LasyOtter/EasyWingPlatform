package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Flie 实体
 * <p>
 * 对应表 <code>BASE_Flie</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_Flie")
public class Flie extends ScmBaseEntity {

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
     * FileType
     */
    @TableField("FileType")
    private String fileType;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * Category2
     */
    @TableField("Category2")
    private String category2;

    /**
     * SourceId
     */
    @TableField("SourceId")
    private String sourceId;

    /**
     * SourceTable
     */
    @TableField("SourceTable")
    private String sourceTable;

    /**
     * IsDeleted
     */
    @TableField("IsDeleted")
    private Boolean isDeleted;

}

