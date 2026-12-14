package com.easywing.platform.scm.common.constant;

/**
 * SCM 统一状态字典
 * <p>
 * 与 SCM 数据库设计文档全局状态字典保持一致，用于单据流转。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public final class ScmStatus {

    private ScmStatus() {
    }

    /** 草稿 */
    public static final String DRAFT = "DRAFT";

    /** 待审批 */
    public static final String PENDING = "PENDING";

    /** 已审批 */
    public static final String APPROVED = "APPROVED";

    /** 已驳回 */
    public static final String REJECTED = "REJECTED";

    /** 已完成 */
    public static final String COMPLETED = "COMPLETED";

    /** 已取消 */
    public static final String CANCELLED = "CANCELLED";
}
