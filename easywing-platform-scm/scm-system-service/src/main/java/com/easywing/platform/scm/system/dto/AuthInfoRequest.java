package com.easywing.platform.scm.system.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 认证信息查询请求
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public class AuthInfoRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String username;
}
