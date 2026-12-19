package com.easywing.platform.scm.system.service.impl;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.system.mapper.ScmUserMapper;
import com.easywing.platform.scm.system.service.ScmUserService;
import com.easywing.platform.scm.system.vo.ScmUserRow;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * SCM 用户服务实现（方案 A）
 * <p>
 * 读写平台 {@code sys_user}：平台字段（username/password/real_name/status/super_admin）
 * 由平台维护，SCM 只更新 {@code scm_} 前缀的业务列。
 * 设计师代号规则完整保留原系统语义：3 位数字、两号不能相同、全局不重复、
 * 值为 000 时按全局最大号 +1 自动生成（最小 101）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ScmUserServiceImpl implements ScmUserService {

    private static final Pattern THREE_DIGITS = Pattern.compile("^[0-9]{3}$");

    private final ScmUserMapper userMapper;
    private final String userTable;

    public ScmUserServiceImpl(
            ScmUserMapper userMapper, @Value("${scm.user.table:maku_boot.sys_user}") String userTable) {
        ScmUserMapper.validateTable(userTable);
        this.userMapper = userMapper;
        this.userTable = userTable;
    }

    private static Object valueOf(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    private static String str(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private static Integer integer(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        try {
            return Integer.valueOf(v.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private static Long lng(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try {
            return Long.valueOf(v.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private static LocalDateTime date(Object v) {
        if (v instanceof LocalDateTime ldt) return ldt;
        return null;
    }

    private static boolean bool(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean b) return b;
        if (v instanceof Number n) return n.intValue() != 0;
        return "1".equals(v.toString()) || "true".equalsIgnoreCase(v.toString());
    }

    private ScmUserRow toRow(Map<String, Object> r) {
        ScmUserRow u = new ScmUserRow();
        u.setId(lng(valueOf(r, "id")));
        u.setUserName(str(valueOf(r, "username")));
        u.setFullName(str(valueOf(r, "real_name")));
        u.setIsEnabled(bool(valueOf(r, "status")));
        u.setIsSuper(bool(valueOf(r, "super_admin")));
        u.setVdId(str(valueOf(r, "scm_vd_id")));
        u.setOrgId(integer(valueOf(r, "scm_org_id")));
        u.setOrganizationId(integer(valueOf(r, "scm_organization_id")));
        u.setDesignerCode(str(valueOf(r, "scm_designer_code")));
        u.setDesignerCode2(str(valueOf(r, "scm_designer_code2")));
        u.setScmMemberId(integer(valueOf(r, "scm_member_id")));
        u.setCreateDate(date(valueOf(r, "create_time")));
        u.setModifyDate(date(valueOf(r, "update_time")));
        return u;
    }

    @Override
    public PageResult<ScmUserRow> page(PageQuery query, String keyword, String vdId) {
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String vd = StringUtils.hasText(vdId) ? vdId.trim() : null;
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        long total = userMapper.countUsers(userTable, kw, vd);
        List<Map<String, Object>> rows =
                userMapper.selectUserPage(userTable, kw, vd, pageSize, (pageNum - 1) * pageSize);
        List<ScmUserRow> records = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            records.add(toRow(r));
        }
        return PageResult.of(records, total);
    }

    @Override
    public ScmUserRow detail(Long id) {
        Map<String, Object> row = userMapper.selectUserById(userTable, id);
        if (row == null || row.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "用户不存在: " + id);
        }
        return toRow(row);
    }

    @Override
    public void updateScmProfile(Long id, ScmUserRow row) {
        if (userMapper.countUserById(userTable, id) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "用户不存在: " + id);
        }
        checkDesignerCode(row, "EDIT");
        userMapper.updateScmProfile(
                userTable,
                row.getVdId(),
                row.getOrgId(),
                row.getOrganizationId(),
                row.getDesignerCode(),
                row.getDesignerCode2(),
                LocalDateTime.now(),
                id);
    }

    @Override
    public void checkDesignerCode(ScmUserRow row, String operType) {
        String code1 =
                row.getDesignerCode() == null ? "" : row.getDesignerCode().trim();
        String code2 =
                row.getDesignerCode2() == null ? "" : row.getDesignerCode2().trim();
        row.setDesignerCode(code1.isEmpty() ? null : code1);
        row.setDesignerCode2(code2.isEmpty() ? null : code2);
        if (code1.isEmpty() && code2.isEmpty()) {
            return;
        }

        List<String> codes = new ArrayList<>();
        if (!code1.isEmpty()) codes.add(code1);
        if (!code2.isEmpty()) codes.add(code2);
        for (String code : codes) {
            if (!THREE_DIGITS.matcher(code).matches()) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "设计师代号必须为3位数的数字");
            }
        }
        if (!code1.isEmpty() && code1.equals(code2)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "设计师代号和设计师代号2不能一致");
        }

        // 000 → 全局最大号 +1（最小 101）
        if ("000".equals(code1) || "000".equals(code2)) {
            int max = maxDesignerCode();
            int next = Math.max(max + 1, 101);
            String generated = String.format("%03d", next);
            if ("000".equals(code1)) row.setDesignerCode(generated);
            if ("000".equals(code2)) row.setDesignerCode2(generated);
            if ("000".equals(code1) && "000".equals(code2)) {
                // 两号都填 000 时按原系统「两号不能一致」拦截
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "设计师代号和设计师代号2不能一致");
            }
            codes.clear();
            if (row.getDesignerCode() != null) codes.add(row.getDesignerCode());
            if (row.getDesignerCode2() != null) codes.add(row.getDesignerCode2());
        }

        for (String code : codes) {
            List<Long> owners = userMapper.selectDesignerCodeOwners(userTable, code);
            for (Long owner : owners) {
                if (!"EDIT".equalsIgnoreCase(operType) || !owner.equals(row.getId())) {
                    throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "设计师代号【" + code + "】已被使用");
                }
            }
        }
    }

    /** 全库已用设计师代号最大值（两个号一起算） */
    private int maxDesignerCode() {
        List<Map<String, Object>> rows = userMapper.selectAllDesignerCodes(userTable);
        int max = 0;
        for (Map<String, Object> r : rows) {
            for (String key : new String[] {"c1", "c2"}) {
                Object v = valueOf(r, key);
                if (v == null) continue;
                try {
                    max = Math.max(max, Integer.parseInt(v.toString().trim()));
                } catch (NumberFormatException ignored) {
                    // 非纯数字的代号不参与自动生成
                }
            }
        }
        return max;
    }

    @Override
    public boolean isVdUser(Long id) {
        return detail(id).getVdId() != null;
    }
}
