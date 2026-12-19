package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.NoticeViewLog;
import com.easywing.platform.scm.system.mapper.NoticeViewLogMapper;
import com.easywing.platform.scm.system.service.NoticeViewLogService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

/**
 * 通知阅读日志 服务实现
 * <p>
 * noticeId 必填、同一通知同一人只记一次。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class NoticeViewLogServiceImpl extends ServiceImpl<NoticeViewLogMapper, NoticeViewLog>
        implements NoticeViewLogService {

    @Override
    public boolean save(NoticeViewLog e) {
        if (e.getNoticeId() == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "通知ID必填");
        }
        if (e.getCreateDate() == null) {
            e.setCreateDate(LocalDateTime.now());
        }
        if (lambdaQuery()
                .eq(NoticeViewLog::getNoticeId, e.getNoticeId())
                .eq(NoticeViewLog::getCreateBy, e.getCreateBy())
                .exists()) {
            return false;
        }
        return super.save(e);
    }
}
