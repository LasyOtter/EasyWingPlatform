package com.easywing.platform.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.entity.Logistics;
import com.easywing.platform.scm.sales.entity.LogisticsTrack;
import com.easywing.platform.scm.sales.entity.SoHeader;
import com.easywing.platform.scm.sales.mapper.LogisticsMapper;
import com.easywing.platform.scm.sales.mapper.LogisticsTrackMapper;
import com.easywing.platform.scm.sales.mapper.SoHeaderMapper;
import com.easywing.platform.scm.sales.service.LogisticsTrackService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 物流轨迹 服务实现（扩展需求 3）
 * <p>
 * LogisticsId/TrackStatus必填，轨迹时间默认当前、不得早于上一节点；
 * 轨迹节点为「已签收」(SIGNED) 时联动：物流单置已签收 + 回写订单签收。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class LogisticsTrackServiceImpl extends ServiceImpl<LogisticsTrackMapper, LogisticsTrack>
        implements LogisticsTrackService {

    /** 签收节点状态 */
    public static final String TRACK_SIGNED = "SIGNED";

    private final LogisticsMapper logisticsMapper;
    private final SoHeaderMapper soHeaderMapper;

    public LogisticsTrackServiceImpl(LogisticsMapper logisticsMapper, SoHeaderMapper soHeaderMapper) {
        this.logisticsMapper = logisticsMapper;
        this.soHeaderMapper = soHeaderMapper;
    }

    @Override
    public boolean save(LogisticsTrack entity) {
        if (!StringUtils.hasText(entity.getLogisticsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物流单(LogisticsId)必填");
        }
        if (!StringUtils.hasText(entity.getTrackStatus())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "节点状态(TrackStatus)必填");
        }
        Logistics logistics = logisticsMapper.selectById(entity.getLogisticsId());
        if (logistics == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "物流单不存在: " + entity.getLogisticsId());
        }
        if (entity.getTrackTime() == null) {
            entity.setTrackTime(LocalDateTime.now());
        }
        // 轨迹时间不得早于该物流单最新节点
        LogisticsTrack last = lambdaQuery()
                .eq(LogisticsTrack::getLogisticsId, entity.getLogisticsId())
                .orderByDesc(LogisticsTrack::getTrackTime)
                .last("LIMIT 1")
                .one();
        if (last != null && entity.getTrackTime().isBefore(last.getTrackTime())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "轨迹时间不可早于上一节点: " + last.getTrackTime());
        }
        boolean ok = super.save(entity);
        // 签收节点联动：物流单置已签收 + 回写订单签收
        if (TRACK_SIGNED.equals(entity.getTrackStatus())) {
            logisticsMapper.update(
                    null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Logistics>()
                            .eq(Logistics::getId, entity.getLogisticsId())
                            .set(Logistics::getStatus, LogisticsServiceImpl.SIGNED)
                            .set(Logistics::getSignDate, LocalDateTime.now()));
            if (StringUtils.hasText(logistics.getOrderId())) {
                soHeaderMapper.update(
                        null,
                        new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SoHeader>()
                                .eq(SoHeader::getHeadId, logistics.getOrderId())
                                .set(SoHeader::getOrderStatus, LogisticsServiceImpl.SIGNED)
                                .set(SoHeader::getSignDate, LocalDateTime.now()));
            }
        }
        return ok;
    }
}
