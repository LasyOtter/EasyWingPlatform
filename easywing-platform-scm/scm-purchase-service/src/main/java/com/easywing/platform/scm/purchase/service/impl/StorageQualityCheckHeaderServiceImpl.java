package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.client.ProductionReturnClient;
import com.easywing.platform.scm.purchase.entity.MtrReceiveHeader;
import com.easywing.platform.scm.purchase.entity.StorageQualityCheckHeader;
import com.easywing.platform.scm.purchase.entity.StorageQualityCheckLine;
import com.easywing.platform.scm.purchase.mapper.MtrReceiveHeaderMapper;
import com.easywing.platform.scm.purchase.mapper.StorageQualityCheckHeaderMapper;
import com.easywing.platform.scm.purchase.service.StorageQualityCheckHeaderService;
import com.easywing.platform.scm.purchase.service.StorageQualityCheckLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

/**
 * 采购质检单 服务实现（Task 52）
 * <p>
 * 状态存 Att4：PENDING(待质检) -> CHECKING(质检中) -> PASSED(合格)/FAILED(不合格)。
 * 提交判定后锁定不可编辑/删除；质检结果回写收货单 Att4。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StorageQualityCheckHeaderServiceImpl
        extends ServiceImpl<StorageQualityCheckHeaderMapper, StorageQualityCheckHeader>
        implements StorageQualityCheckHeaderService {

    /** 质检中 */
    private static final String CHECKING = "CHECKING";
    /** 合格 */
    private static final String PASSED = "PASSED";
    /** 不合格 */
    private static final String FAILED = "FAILED";

    /** 质检行判定值：通过/不通过 */
    public static final String CHECK_PASS = "PASS";
    public static final String CHECK_FAIL = "FAIL";

    private final StorageQualityCheckLineService lineService;
    private final MtrReceiveHeaderMapper mtrReceiveHeaderMapper;
    private final ProductionReturnClient returnClient;

    public StorageQualityCheckHeaderServiceImpl(StorageQualityCheckLineService lineService,
                                                MtrReceiveHeaderMapper mtrReceiveHeaderMapper,
                                                ProductionReturnClient returnClient) {
        this.lineService = lineService;
        this.mtrReceiveHeaderMapper = mtrReceiveHeaderMapper;
        this.returnClient = returnClient;
    }

    @Override
    public boolean save(StorageQualityCheckHeader entity) {
        if (!StringUtils.hasText(entity.getPoMtrReceiveId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联收货单(PoMtrReceiveId)必填");
        }
        if (!StringUtils.hasText(entity.getAtt4())) {
            entity.setAtt4(PENDING);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(StorageQualityCheckHeader entity) {
        StorageQualityCheckHeader old = getById(entity.getHeadId());
        if (old != null && locked(old.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已提交判定的质检单不可编辑");
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        StorageQualityCheckHeader old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购质检单不存在: " + id);
        }
        if (locked(old.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已提交判定的质检单不可删除");
        }
        return super.removeById(id);
    }

    @Override
    public void startCheck(String id) {
        StorageQualityCheckHeader e = getOrThrow(id);
        if (!PENDING.equals(e.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待质检(PENDING)状态可开始质检");
        }
        lambdaUpdate().eq(StorageQualityCheckHeader::getHeadId, id)
                .set(StorageQualityCheckHeader::getAtt4, CHECKING)
                .update();
    }

    @Override
    public void submitResult(String id) {
        StorageQualityCheckHeader e = getOrThrow(id);
        if (locked(e.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "质检结果已提交");
        }
        List<StorageQualityCheckLine> lines = lineService.lambdaQuery()
                .eq(StorageQualityCheckLine::getHeadId, id).list();
        if (lines.isEmpty()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "质检单无质检行，不可提交判定");
        }
        boolean hasFail = false;
        for (StorageQualityCheckLine line : lines) {
            if (!CHECK_PASS.equals(line.getCheckStatus())
                    && !CHECK_FAIL.equals(line.getCheckStatus())) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                        "质检行未完成判定: " + line.getMtrCodeId());
            }
            if (CHECK_FAIL.equals(line.getCheckStatus())) {
                hasFail = true;
            }
        }
        String result = hasFail ? FAILED : PASSED;
        lambdaUpdate().eq(StorageQualityCheckHeader::getHeadId, id)
                .set(StorageQualityCheckHeader::getAtt4, result)
                .update();
        // 回写收货单质检结果（收货单状态同样存 Att4）
        mtrReceiveHeaderMapper.update(null, new LambdaUpdateWrapper<MtrReceiveHeader>()
                .eq(MtrReceiveHeader::getHeadId, e.getPoMtrReceiveId())
                .set(MtrReceiveHeader::getAtt4, result));
        // 不合格自动触发退货申请（Feign 生产服务 /api/v1/returns，单号确定性保证幂等）
        if (hasFail) {
            Map<String, Object> ret = new HashMap<>();
            ret.put("orderNum", "QC" + id.replace("-", ""));
            ret.put("att4", "DRAFT");
            ret.put("remark", "质检不合格自动退货申请: " + id);
            var remote = returnClient.create(ret);
            if (!remote.isSuccess()) {
                throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                        "退货申请创建失败: " + remote.getMessage());
            }
        }
    }

    /** 已提交判定（PASSED/FAILED）后锁定 */
    private boolean locked(String att4) {
        return PASSED.equals(att4) || FAILED.equals(att4);
    }

    private StorageQualityCheckHeader getOrThrow(String id) {
        StorageQualityCheckHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购质检单不存在: " + id);
        }
        return e;
    }
}
