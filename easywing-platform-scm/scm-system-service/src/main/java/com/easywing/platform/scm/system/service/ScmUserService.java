package com.easywing.platform.scm.system.service;

import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.system.vo.ScmUserRow;

/**
 * SCM 用户服务（方案 A：用户主数据统一到平台 sys_user）
 * <p>
 * SCM 侧不再维护独立的 SYS_Member 账号，改为在平台用户上附加业务维度：
 * 供应商绑定（scm_vd_id）、组织（scm_org_id）、品牌（scm_organization_id）、
 * 设计师代号（scm_designer_code / scm_designer_code2）。
 * 平台负责登录、密码、启用状态、角色与菜单权限。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ScmUserService {

    /** 分页查询（可按用户名/姓名/供应商筛） */
    PageResult<ScmUserRow> page(PageQuery query, String keyword, String vdId);

    /** 详情 */
    ScmUserRow detail(Long id);

    /** 更新 SCM 业务维度（不动平台账号字段） */
    void updateScmProfile(Long id, ScmUserRow row);

    /** 设计师代号校验（3 位数字、两号不同、全局唯一；000 自动生成） */
    void checkDesignerCode(ScmUserRow row, String operType);

    /** 是否供应商用户 */
    boolean isVdUser(Long id);
}
