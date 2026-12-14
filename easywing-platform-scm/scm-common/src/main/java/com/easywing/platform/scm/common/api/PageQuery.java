package com.easywing.platform.scm.common.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 分页查询请求
 * <p>
 * 与 SCM REST API 文档约定的 <code>{page,size,keyword}</code> 结构保持一致。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public class PageQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 页码（从 1 开始）
     */
    private long page = 1;

    /**
     * 每页条数
     */
    private long size = 20;

    /**
     * 关键字（模糊检索）
     */
    private String keyword;

    /**
     * 转换为 MyBatis-Plus 分页对象
     */
    public <T> Page<T> toPage() {
        return new Page<>(page, size);
    }
}
