package com.easywing.platform.scm.design.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import java.util.List;
import java.util.Map;

/**
 * 跨表查询的 Wrapper 执行辅助
 * <p>
 * {@code DesignLookupMapper} 是 {@code @Mapper} 接口（有 MyBatis 代理实例），但查询跨越多张实体表，
 * 不能单独继承某一个实体（{@code BaseMapper<T>.selectXxx(Wrapper<T>)} 的泛型固定为 T）。
 * <p>
 * 这里通过 {@link SqlHelper#execute(Class, SFunction)} 以实体类型定位其已注册的 Mapper，
 * 用 BaseMapper 的 {@code selectList} / {@code selectMaps} / {@code selectCount} 语句执行单表
 * Wrapper 查询：表名由实体上的 {@code @TableName} 决定，条件由 {@link Wrapper} 生成，
 * 投影列（含 {@code AS} 别名）由 {@code QueryWrapper.select(...)} 提供，不拼接任何手写 SQL。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public final class LookupQuerySupport {

    private LookupQuerySupport() {}

    /** 单表 selectMaps（实体对应 Mapper 的 selectMaps 语句） */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> List<Map<String, Object>> maps(Class<T> entityClass, Wrapper<T> wrapper) {
        return (List<Map<String, Object>>)
                (List) SqlHelper.execute(entityClass, (SFunction<BaseMapper<T>, List>) m -> m.selectMaps(wrapper));
    }

    /** 单表 selectList */
    public static <T> List<T> list(Class<T> entityClass, Wrapper<T> wrapper) {
        return SqlHelper.execute(entityClass, m -> m.selectList(wrapper));
    }

    /** 单表 selectCount */
    public static <T> long count(Class<T> entityClass, Wrapper<T> wrapper) {
        Long n = SqlHelper.execute(entityClass, m -> m.selectCount(wrapper));
        return n == null ? 0L : n;
    }
}
