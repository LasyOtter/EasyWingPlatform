package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.client.ProductionStorageOrderClient;
import com.easywing.platform.scm.purchase.entity.StorageQualityHeader;
import com.easywing.platform.scm.purchase.mapper.StorageQualityHeaderMapper;
import com.easywing.platform.scm.purchase.service.StorageQualityHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

/**
 * 入库质检单 服务实现（Task 52）
 * <p>
 * PoMtrReceiveId必填；状态存 Att4：PENDING(待质检) -> STORED(已入库)。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StorageQualityHeaderServiceImpl
        extends ServiceImpl<StorageQualityHeaderMapper, StorageQualityHeader>
        implements StorageQualityHeaderService {

    /** 已入库 */
    private static final String STORED = "STORED";

    private final ProductionStorageOrderClient storageOrderClient;

    public StorageQualityHeaderServiceImpl(ProductionStorageOrderClient storageOrderClient) {
        this.storageOrderClient = storageOrderClient;
    }

    @Override
    public boolean save(StorageQualityHeader entity) {
        if (!StringUtils.hasText(entity.getPoMtrReceiveId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联收货单(PoMtrReceiveId)必填");
        }
        if (!StringUtils.hasText(entity.getAtt4())) {
            entity.setAtt4(PENDING);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(StorageQualityHeader entity) {
        StorageQualityHeader old = getById(entity.getHeadId());
        if (old != null && STORED.equals(old.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已入库质检单不可编辑");
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        StorageQualityHeader old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库质检单不存在: " + id);
        }
        if (STORED.equals(old.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已入库质检单不可删除");
        }
        return super.removeById(id);
    }

    @Override
    public void complete(String id) {
        StorageQualityHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库质检单不存在: " + id);
        }
        if (STORED.equals(e.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "质检单已入库");
        }
        // 质检合格自动生成入库单（Feign 生产服务 /api/v1/storage-orders，单号确定性保证幂等）
        Map<String, Object> in = new HashMap<>();
        in.put("orderNum", "QC" + id.replace("-", ""));
        in.put("storageCategory", "QUALITY");
        in.put("remark", "质检合格自动入库: " + id);
        var remote = storageOrderClient.create(in);
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "入库单创建失败: " + remote.getMessage());
        }
        e.setAtt4(STORED);
        super.updateById(e);
    }
}
