package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.purchase.entity.MaterielHeader;
import com.easywing.platform.scm.purchase.entity.MtrReceiveHeader;
import com.easywing.platform.scm.purchase.entity.StorageQualityHeader;
import com.easywing.platform.scm.purchase.entity.Vendor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * StorageQualityHeader Mapper
 * <p>
 * 原注解式关联 SQL 已改为 MyBatis-Plus 单表 Wrapper 查询 + Java 内存合并：
 * PO_StorageQualityHeader → PO_MtrReceiveHeader → PO_MaterielHeader → VD_Vendor 逐跳回填。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface StorageQualityHeaderMapper extends BaseMapper<StorageQualityHeader> {

    /**
     * 入库质检单打印抬头（原 {@code MtrIn_Print}）：关联采购收货单、申购单与供应商。
     * <p>列名别名保持原样；调用方取首行（原 queryForList().stream().findFirst() 语义）。
     */
    default List<Map<String, Object>> selectPrintOrderInfo(@Param("headId") String headId) {
        StorageQualityHeader psh = this.selectOne(new LambdaQueryWrapper<StorageQualityHeader>()
                .select(
                        StorageQualityHeader::getHeadId,
                        StorageQualityHeader::getPoMtrReceiveId,
                        StorageQualityHeader::getCreateDate,
                        StorageQualityHeader::getRemark)
                .eq(StorageQualityHeader::getHeadId, headId));
        if (psh == null) {
            return new ArrayList<>();
        }
        String orderNum = null;
        String poOrderNum = null;
        String vdShortName = null;
        if (psh.getPoMtrReceiveId() != null) {
            MtrReceiveHeader prh = com.baomidou.mybatisplus.extension.toolkit.Db.getOne(new LambdaQueryWrapper<
                            MtrReceiveHeader>()
                    .select(MtrReceiveHeader::getHeadId, MtrReceiveHeader::getOrderNum, MtrReceiveHeader::getPoMtrId)
                    .eq(MtrReceiveHeader::getHeadId, psh.getPoMtrReceiveId()));
            if (prh != null) {
                orderNum = prh.getOrderNum();
                if (prh.getPoMtrId() != null) {
                    MaterielHeader pmh = com.baomidou.mybatisplus.extension.toolkit.Db.getOne(new LambdaQueryWrapper<
                                    MaterielHeader>()
                            .select(MaterielHeader::getHeadId, MaterielHeader::getOrderNum, MaterielHeader::getVdId)
                            .eq(MaterielHeader::getHeadId, prh.getPoMtrId()));
                    if (pmh != null) {
                        poOrderNum = pmh.getOrderNum();
                        if (pmh.getVdId() != null) {
                            Vendor v = com.baomidou.mybatisplus.extension.toolkit.Db.getOne(
                                    new LambdaQueryWrapper<Vendor>()
                                            .select(Vendor::getId, Vendor::getVdShortName)
                                            .eq(Vendor::getId, pmh.getVdId()));
                            vdShortName = v == null ? null : v.getVdShortName();
                        }
                    }
                }
            }
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("createDate", psh.getCreateDate());
        row.put("remark", psh.getRemark());
        row.put("orderNum", orderNum);
        row.put("poOrderNum", poOrderNum);
        row.put("vdShortName", vdShortName);
        List<Map<String, Object>> out = new ArrayList<>();
        out.add(row);
        return out;
    }
}
