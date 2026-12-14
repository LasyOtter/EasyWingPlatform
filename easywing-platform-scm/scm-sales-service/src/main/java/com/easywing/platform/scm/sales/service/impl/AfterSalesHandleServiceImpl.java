package com.easywing.platform.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.entity.AfterSales;
import com.easywing.platform.scm.sales.entity.AfterSalesHandle;
import com.easywing.platform.scm.sales.mapper.AfterSalesHandleMapper;
import com.easywing.platform.scm.sales.mapper.AfterSalesMapper;
import com.easywing.platform.scm.sales.service.AfterSalesHandleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 售后处理记录 服务实现（扩展需求 4）
 * <p>
 * AfterSalesId/HandleContent必填，处理时间默认当前；
 * 工单已关闭(CLOSED)后不可追加记录。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AfterSalesHandleServiceImpl extends ServiceImpl<AfterSalesHandleMapper, AfterSalesHandle>
        implements AfterSalesHandleService {

    private final AfterSalesMapper afterSalesMapper;

    public AfterSalesHandleServiceImpl(AfterSalesMapper afterSalesMapper) {
        this.afterSalesMapper = afterSalesMapper;
    }

    @Override
    public boolean save(AfterSalesHandle entity) {
        if (!StringUtils.hasText(entity.getAfterSalesId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "售后工单(AfterSalesId)必填");
        }
        if (!StringUtils.hasText(entity.getHandleContent())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "处理内容(HandleContent)必填");
        }
        AfterSales afterSales = afterSalesMapper.selectById(entity.getAfterSalesId());
        if (afterSales == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "售后工单不存在: " + entity.getAfterSalesId());
        }
        if ("CLOSED".equals(afterSales.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已关闭工单不可追加处理记录");
        }
        if (entity.getHandleTime() == null) {
            entity.setHandleTime(LocalDateTime.now());
        }
        return super.save(entity);
    }
}
