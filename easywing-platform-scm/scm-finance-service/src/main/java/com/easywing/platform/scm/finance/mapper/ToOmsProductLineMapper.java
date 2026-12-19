package com.easywing.platform.scm.finance.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.easywing.platform.scm.finance.entity.ToOmsProductHeader;
import com.easywing.platform.scm.finance.entity.ToOmsProductLine;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ToOmsProductLine Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ToOmsProductLineMapper extends BaseMapper<ToOmsProductLine> {

    /** 取待同步明细行（原 ToOms/ToOms2）：指定行按行取；否则取全部未成功同步的行 */
    default List<Map<String, Object>> selectPendingSyncLines(@Param("lineIds") List<String> lineIds) {
        QueryWrapper<ToOmsProductLine> q = Wrappers.query();
        q.select("LineId AS lineId", "HeadId AS headId", "ItemSpu AS itemSpu", "ColorCode AS colorCode");
        if (lineIds != null && !lineIds.isEmpty()) {
            q.in("LineId", lineIds);
        } else {
            // 原 SQL：JOIN LOG_ToOmsProductHeader h ON h.HeadId = l.HeadId WHERE h.Status IS NULL OR h.Status <> 1
            // 拆为两步单表查询：先取未成功同步的抬头 Id，再用它们过滤明细行
            Set<String> headIds = new HashSet<>();
            List<ToOmsProductHeader> headers = Db.lambdaQuery(ToOmsProductHeader.class)
                    .select(ToOmsProductHeader::getHeadId, ToOmsProductHeader::getStatus)
                    .and(w -> w.isNull(ToOmsProductHeader::getStatus).or().ne(ToOmsProductHeader::getStatus, 1))
                    .list();
            for (ToOmsProductHeader h : headers) {
                if (h.getHeadId() != null) {
                    headIds.add(h.getHeadId());
                }
            }
            if (headIds.isEmpty()) {
                return new ArrayList<>();
            }
            q.in("HeadId", headIds);
        }
        List<Map<String, Object>> rows = this.selectMaps(q);
        List<Map<String, Object>> out = new ArrayList<>(rows.size());
        for (Map<String, Object> r : rows) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", value(r, "lineId"));
            row.put("headId", value(r, "headId"));
            row.put("itemSpu", value(r, "itemSpu"));
            row.put("colorCode", value(r, "colorCode"));
            out.add(row);
        }
        return out;
    }

    default Object value(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> en : row.entrySet()) {
            if (en.getKey() != null && en.getKey().equalsIgnoreCase(key)) {
                return en.getValue();
            }
        }
        return null;
    }
}
