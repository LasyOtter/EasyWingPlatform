package com.easywing.platform.scm.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.system.entity.Holiday;

/**
 * Holiday 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface HolidayService extends IService<Holiday> {

    /**
     * 同步指定年份的工作日/节假日基础数据（原 Holiday.SyncAndInitHoliday，无外部数据源时只补齐周末标记）。
     * <p>新系统没有法定节假日外部数据源，本方法生成当年全部日期的工作日标记：
     * 周六/周日为休息日（ChangeType=0），工作日为 1；已存在行按日期更新 holidayName 为空保留原值。
     *
     * @return 同步行数
     */
    int syncYear(int year);
}
