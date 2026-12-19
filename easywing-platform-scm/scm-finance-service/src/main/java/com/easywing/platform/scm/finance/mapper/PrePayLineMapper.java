package com.easywing.platform.scm.finance.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.easywing.platform.scm.finance.entity.PrePayLine;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * PrePayLine Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface PrePayLineMapper extends BaseMapper<PrePayLine> {

    /** 预付款单打印明细（原 Print_PrePay） */
    default List<Map<String, Object>> selectPrintLines(@Param("headId") String headId) {
        QueryWrapper<PrePayLine> q = Wrappers.query();
        q.select(
                        "OrderNum AS orderNum",
                        "PreStyle AS preStyle",
                        "SkcCode AS skcCode",
                        "PrePayPer AS prePayPer",
                        "PrePayAmt AS prePayAmt",
                        "IsHandSettle AS isHandSettle",
                        "Remark AS remark")
                .eq("HeadId", headId)
                .orderByAsc("OrderNum");
        return this.selectMaps(q);
    }
}
