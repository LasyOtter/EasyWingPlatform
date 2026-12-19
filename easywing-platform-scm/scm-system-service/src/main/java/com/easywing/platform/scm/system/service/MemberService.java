package com.easywing.platform.scm.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.system.entity.Member;

/**
 * 用户管理 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface MemberService extends IService<Member> {

    /**
     * 设计师代号检查及自动生成（移植原 BLL.Member.CheckDesignIdftCode）。
     * <p>规则：代号必须为 3 位数字；两个代号不能一致；不能与他人任一代号重复；
     * 值为 "000" 时按全局最大可用编号 +1 自动生成（最小从 101 起）。
     *
     * @param member          待校验成员（代号为空则跳过，代号为 000 时会被原地改写为新号）
     * @param operType        ADD / EDIT（编辑时排除自身）
     */
    void checkDesignerCode(Member member, String operType);
}
