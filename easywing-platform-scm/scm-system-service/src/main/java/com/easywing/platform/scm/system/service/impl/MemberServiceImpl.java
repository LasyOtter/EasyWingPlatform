package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.Member;
import com.easywing.platform.scm.system.mapper.MemberMapper;
import com.easywing.platform.scm.system.service.MemberService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 用户管理 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    private static final Pattern THREE_DIGITS = Pattern.compile("^[0-9]{3}$");

    private final JdbcTemplate jdbcTemplate;

    public MemberServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void checkDesignerCode(Member member, String operType) {
        String code1 = trim(member.getDesignerIdtfCode());
        String code2 = trim(member.getDesignerIdtfCode2());
        member.setDesignerIdtfCode(code1.isEmpty() ? null : code1);
        member.setDesignerIdtfCode2(code2.isEmpty() ? null : code2);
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
        if (code1.equals(code2) && !code1.isEmpty()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "设计师代号和设计师代号2不能一致");
        }

        boolean isAdd = "ADD".equalsIgnoreCase(operType);
        List<String> used = new ArrayList<>();
        if (isAdd) {
            for (Member m : lambdaQuery()
                    .and(w -> w.in(Member::getDesignerIdtfCode, codes).or().in(Member::getDesignerIdtfCode2, codes))
                    .list()) {
                collectUsed(used, codes, m);
            }
        } else {
            for (Member m : lambdaQuery()
                    .ne(Member::getId, member.getId())
                    .and(w -> w.in(Member::getDesignerIdtfCode, codes).or().in(Member::getDesignerIdtfCode2, codes))
                    .list()) {
                collectUsed(used, codes, m);
            }
        }
        if (!used.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "设计师代号【" + String.join("、", used) + "】已被使用，请使用其他代号");
        }

        // 自动编号：值为 000 时取全局最大值 +1（最小 101），两个代号依次递增
        Integer maxNum = null;
        if ("000".equals(code1) || "000".equals(code2)) {
            String maxCode = jdbcTemplate.queryForObject("""
                    SELECT MAX(c) FROM (
                      SELECT DesignerIdtfCode AS c FROM SYS_Member WHERE DesignerIdtfCode IS NOT NULL
                      UNION ALL
                      SELECT DesignerIdtfCode2 AS c FROM SYS_Member WHERE DesignerIdtfCode2 IS NOT NULL
                    ) t
                    """, String.class);
            int parsed = 100;
            if (StringUtils.hasText(maxCode)) {
                try {
                    parsed = Integer.parseInt(maxCode.trim());
                } catch (NumberFormatException ex) {
                    parsed = 100;
                }
            }
            maxNum = Math.max(parsed, 100);
        }
        if ("000".equals(code1)) {
            maxNum++;
            member.setDesignerIdtfCode(String.format("%03d", maxNum));
        }
        if ("000".equals(code2)) {
            maxNum++;
            member.setDesignerIdtfCode2(String.format("%03d", maxNum));
        }
    }

    private static void collectUsed(List<String> used, List<String> codes, Member m) {
        if (StringUtils.hasText(m.getDesignerIdtfCode()) && codes.contains(m.getDesignerIdtfCode().trim())
                && !used.contains(m.getDesignerIdtfCode().trim())) {
            used.add(m.getDesignerIdtfCode().trim());
        }
        if (StringUtils.hasText(m.getDesignerIdtfCode2()) && codes.contains(m.getDesignerIdtfCode2().trim())
                && !used.contains(m.getDesignerIdtfCode2().trim())) {
            used.add(m.getDesignerIdtfCode2().trim());
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
