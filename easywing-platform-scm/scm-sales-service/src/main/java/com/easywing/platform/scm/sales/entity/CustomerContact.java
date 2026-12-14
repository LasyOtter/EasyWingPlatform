package com.easywing.platform.scm.sales.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 客户联系人 实体
 * <p>
 * 对应表 <code>CustomerContact</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("CustomerContact")
public class CustomerContact extends ScmBaseEntity {

    /**
     * CustomerId
     */
    @TableField("CustomerId")
    private String customerId;

    /**
     * ContactName
     */
    @TableField("ContactName")
    private String contactName;

    /**
     * Position
     */
    @TableField("Position")
    private String position;

    /**
     * Phone
     */
    @TableField("Phone")
    private String phone;

    /**
     * Email
     */
    @TableField("Email")
    private String email;

    /**
     * IsDefault
     */
    @TableField("IsDefault")
    private Boolean isDefault;

}

