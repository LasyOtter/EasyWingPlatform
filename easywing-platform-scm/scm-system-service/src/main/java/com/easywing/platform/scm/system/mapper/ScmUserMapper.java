package com.easywing.platform.scm.system.mapper;

import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 平台 sys_user 表的 SCM 业务列访问 Mapper。
 * <p>
 * 表名由 {@code scm.user.table} 配置，调用方以 {@link #validateTable(String)} 校验后传入；
 * 原 SQL 注解已移除，改由 {@link SqlRunner} 执行动态表名查询（表名经白名单校验后
 * 拼接，其余参数一律以占位符绑定）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ScmUserMapper {

    String USER_COLUMNS = "id, username, real_name, status, super_admin, scm_vd_id, scm_org_id,"
            + " scm_organization_id, scm_designer_code, scm_designer_code2,"
            + " scm_member_id, create_time, update_time";

    /** 表名白名单：字母/数字/下划线/点，允许 schema.table */
    static void validateTable(String tableName) {
        if (tableName == null || !tableName.matches("^[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)?$")) {
            throw new IllegalArgumentException("非法用户表名: " + tableName);
        }
    }

    default long countUsers(
            @Param("tableName") String tableName, @Param("keyword") String keyword, @Param("vdId") String vdId) {
        validateTable(tableName);
        StringBuilder sql =
                new StringBuilder("SELECT COUNT(*) FROM " + tableName + " WHERE (deleted = 0 OR deleted IS NULL)");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (username LIKE ? OR real_name LIKE ?)");
            String like = "%" + keyword + "%";
            args.add(like);
            args.add(like);
        }
        if (vdId != null && !vdId.isEmpty()) {
            sql.append(" AND scm_vd_id = ?");
            args.add(vdId);
        }
        Object n = SqlRunner.db().selectObj(sql.toString(), args.toArray());
        return n instanceof Number num ? num.longValue() : 0L;
    }

    default List<Map<String, Object>> selectUserPage(
            @Param("tableName") String tableName,
            @Param("keyword") String keyword,
            @Param("vdId") String vdId,
            @Param("size") int size,
            @Param("offset") int offset) {
        validateTable(tableName);
        StringBuilder sql = new StringBuilder(
                "SELECT " + USER_COLUMNS + " FROM " + tableName + " WHERE (deleted = 0 OR deleted IS NULL)");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (username LIKE ? OR real_name LIKE ?)");
            String like = "%" + keyword + "%";
            args.add(like);
            args.add(like);
        }
        if (vdId != null && !vdId.isEmpty()) {
            sql.append(" AND scm_vd_id = ?");
            args.add(vdId);
        }
        sql.append(" ORDER BY id LIMIT ? OFFSET ?");
        args.add(size);
        args.add(offset);
        return SqlRunner.db().selectList(sql.toString(), args.toArray());
    }

    default Map<String, Object> selectUserById(@Param("tableName") String tableName, @Param("id") Long id) {
        validateTable(tableName);
        return SqlRunner.db().selectOne("SELECT " + USER_COLUMNS + " FROM " + tableName + " WHERE id = ?", id);
    }

    default long countUserById(@Param("tableName") String tableName, @Param("id") Long id) {
        validateTable(tableName);
        Object n = SqlRunner.db().selectObj("SELECT COUNT(*) FROM " + tableName + " WHERE id = ?", id);
        return n instanceof Number num ? num.longValue() : 0L;
    }

    @Update(
            """
            UPDATE ${tableName}
               SET scm_vd_id = #{vdId}, scm_org_id = #{orgId},
                   scm_organization_id = #{organizationId},
                   scm_designer_code = #{designerCode}, scm_designer_code2 = #{designerCode2},
                   update_time = #{updateTime}
             WHERE id = #{id}
            """)
    int updateScmProfile(
            @Param("tableName") String tableName,
            @Param("vdId") String vdId,
            @Param("orgId") Integer orgId,
            @Param("organizationId") Integer organizationId,
            @Param("designerCode") String designerCode,
            @Param("designerCode2") String designerCode2,
            @Param("updateTime") LocalDateTime updateTime,
            @Param("id") Long id);

    default List<Long> selectDesignerCodeOwners(@Param("tableName") String tableName, @Param("code") String code) {
        validateTable(tableName);
        List<Object> objs = SqlRunner.db()
                .selectObjs(
                        "SELECT id FROM " + tableName
                                + " WHERE (deleted = 0 OR deleted IS NULL) AND (scm_designer_code = ? OR scm_designer_code2 = ?)",
                        code,
                        code);
        List<Long> ids = new ArrayList<>();
        for (Object o : objs) {
            if (o instanceof Number n) {
                ids.add(n.longValue());
            } else if (o != null) {
                ids.add(Long.valueOf(o.toString()));
            }
        }
        return ids;
    }

    default List<Map<String, Object>> selectAllDesignerCodes(@Param("tableName") String tableName) {
        validateTable(tableName);
        List<Map<String, Object>> rows = SqlRunner.db()
                .selectList("SELECT scm_designer_code AS c1, scm_designer_code2 AS c2 FROM " + tableName
                        + " WHERE (deleted = 0 OR deleted IS NULL)");
        List<Map<String, Object>> out = new ArrayList<>(rows.size());
        for (Map<String, Object> r : rows) {
            // 保留原别名 c1 / c2（不区分大小写匹配）
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("c1", valueOfIgnoreCase(r, "c1"));
            m.put("c2", valueOfIgnoreCase(r, "c2"));
            out.add(m);
        }
        return out;
    }

    private static Object valueOfIgnoreCase(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) {
                return e.getValue();
            }
        }
        return null;
    }
}
