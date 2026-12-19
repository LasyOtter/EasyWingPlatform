package com.easywing.platform.scm.system.mapper;

import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 数据库元信息 / 表浏览 Mapper（原 Admin3/DbController 的直接 SQL 访问）。
 * <p>
 * 原 SQL 注解已全部移除，改由 {@link SqlRunner} 执行（information_schema 元数据
 * 与动态表名无法用实体 Wrapper 表达）；表名由调用方做白名单 + information_schema 存在性校验后
 * 传入，本类再次校验标识符格式后再拼接，其余参数一律以占位符绑定。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface DbMetaMapper {

    default long countTable(@Param("table") String table) {
        Object n = SqlRunner.db()
                .selectObj(
                        "SELECT COUNT(*) FROM information_schema.tables"
                                + " WHERE table_schema = DATABASE() AND table_name = ?",
                        table);
        return n instanceof Number num ? num.longValue() : 0L;
    }

    default List<Map<String, Object>> selectTables(@Param("keyword") String keyword) {
        StringBuilder sql =
                new StringBuilder("SELECT table_name AS tbName, table_comment AS tbDesc, table_rows AS tbRows"
                        + " FROM information_schema.tables"
                        + " WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            String like = "%" + keyword + "%";
            sql.append(" AND (table_name LIKE ? OR table_comment LIKE ?)");
            args.add(like);
            args.add(like);
        }
        sql.append(" ORDER BY table_name");
        return SqlRunner.db().selectList(sql.toString(), args.toArray());
    }

    default List<Map<String, Object>> selectColumns(@Param("table") String table) {
        return SqlRunner.db()
                .selectList(
                        "SELECT column_name AS fieldName, column_type AS fieldType,"
                                + " is_nullable AS nullable, column_key AS fieldKey,"
                                + " column_default AS fieldDefault, column_comment AS fieldDesc"
                                + " FROM information_schema.columns"
                                + " WHERE table_schema = DATABASE() AND table_name = ?"
                                + " ORDER BY ordinal_position",
                        table);
    }

    default long countRows(@Param("table") String table) {
        String safe = requireIdentifier(table);
        Object n = SqlRunner.db().selectObj("SELECT COUNT(*) FROM `" + safe + "`");
        return n instanceof Number num ? num.longValue() : 0L;
    }

    default List<Map<String, Object>> selectRows(
            @Param("table") String table, @Param("size") int size, @Param("offset") int offset) {
        String safe = requireIdentifier(table);
        return SqlRunner.db().selectList("SELECT * FROM `" + safe + "` LIMIT ? OFFSET ?", size, offset);
    }

    /** 合法标识符：字母/数字/下划线，1~64 位（与表名白名单一致） */
    static String requireIdentifier(String table) {
        if (table == null || !table.matches("^[A-Za-z0-9_]{1,64}$")) {
            throw new IllegalArgumentException("非法表名: " + table);
        }
        return table;
    }
}
