package com.easywing.platform.scm.design.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easywing.platform.scm.design.entity.OrderNumExt;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 单号计数器 Mapper（原 {@code BASE_OrderNum} 直接 SQL 访问）
 * <p>
 * 取号仍在同一事务内读取并自增计数器，行锁（{@code SELECT ... FOR UPDATE}）语义由
 * 取号服务在同一事务内串行化保证；读取与更新统一走 MyBatis-Plus 单表 Wrapper，
 * 不再使用 SQL 注解。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface OrderNumMapper {

    /** 读取当年该类别的计数器（按 CurIndex 降序取第一条，等价原 ORDER BY CurIndex DESC LIMIT 1） */
    default List<Map<String, Object>> selectForUpdate(@Param("catagory") String catagory, @Param("year") int year) {
        QueryWrapper<OrderNumExt> qw = new QueryWrapper<>();
        qw.select("Id AS id", "CurIndex AS curIndex");
        qw.eq("Catagory", catagory).eq("OrderYear", year);
        qw.orderByDesc("CurIndex");
        List<OrderNumExt> rows = LookupQuerySupport.list(OrderNumExt.class, qw);
        List<Map<String, Object>> out = new ArrayList<>(rows.size());
        for (OrderNumExt r : rows) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", r.getId());
            row.put("curIndex", r.getCurIndex());
            out.add(row);
        }
        return out;
    }

    /** 计数器不存在时插入初始行 */
    @Insert(
            """
            INSERT INTO BASE_OrderNum (Id, Catagory, OrderYear, OrderMonth, OrderDay, CurIndex, CreateDate)
            VALUES (#{id}, #{catagory}, #{year}, #{month}, #{day}, #{curIndex}, #{createDate})
            """)
    int insertCounter(
            @Param("id") String id,
            @Param("catagory") String catagory,
            @Param("year") int year,
            @Param("month") int month,
            @Param("day") int day,
            @Param("curIndex") long curIndex,
            @Param("createDate") LocalDateTime createDate);

    /** 计数器自增并更新月/日与修改时间 */
    @Update(
            """
            UPDATE BASE_OrderNum
               SET CurIndex = #{curIndex}, OrderMonth = #{month}, OrderDay = #{day}, ModifyDate = #{modifyDate}
             WHERE Id = #{id}
            """)
    int updateCounter(
            @Param("id") String id,
            @Param("curIndex") long curIndex,
            @Param("month") int month,
            @Param("day") int day,
            @Param("modifyDate") LocalDateTime modifyDate);
}
