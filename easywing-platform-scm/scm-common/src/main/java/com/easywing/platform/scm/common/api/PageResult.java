package com.easywing.platform.scm.common.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页响应包装
 * <p>
 * 与 SCM REST API 文档约定的 <code>{records,total}</code> 结构保持一致。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public class PageResult<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前页记录列表
     */
    private List<T> records;

    /**
     * 总记录数
     */
    private long total;

    public PageResult() {
    }

    public PageResult(List<T> records, long total) {
        this.records = records;
        this.total = total;
    }

    /**
     * 由 MyBatis-Plus 分页对象构造
     */
    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(page.getRecords(), page.getTotal());
    }

    /**
     * 由记录列表与总数构造
     */
    public static <T> PageResult<T> of(List<T> records, long total) {
        return new PageResult<>(records, total);
    }
}
