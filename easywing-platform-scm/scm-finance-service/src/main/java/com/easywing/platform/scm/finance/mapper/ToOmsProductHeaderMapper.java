package com.easywing.platform.scm.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.finance.entity.ToOmsProductHeader;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * ToOmsProductHeader Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ToOmsProductHeaderMapper extends BaseMapper<ToOmsProductHeader> {

    /** OMS 同步结果回写：保留原 sysdate 式的 ModifyDate 显式赋值语义 */
    @Update(
            """
            UPDATE LOG_ToOmsProductHeader
               SET Status = #{status}, ToOmsContent = #{toOmsContent},
                   OmsReturnContent = #{omsReturnContent}, SynLog = #{synLog},
                   ModifyDate = #{modifyDate}
             WHERE HeadId = #{headId}
            """)
    int updateSyncResult(
            @Param("status") Integer status,
            @Param("toOmsContent") String toOmsContent,
            @Param("omsReturnContent") String omsReturnContent,
            @Param("synLog") String synLog,
            @Param("modifyDate") LocalDateTime modifyDate,
            @Param("headId") String headId);
}
