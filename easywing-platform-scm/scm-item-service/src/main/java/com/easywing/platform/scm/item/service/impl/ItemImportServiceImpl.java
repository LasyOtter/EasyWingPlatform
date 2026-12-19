package com.easywing.platform.scm.item.service.impl;

import com.alibaba.excel.EasyExcel;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.dto.ImportResult;
import com.easywing.platform.scm.item.dto.ItemExcelRow;
import com.easywing.platform.scm.item.entity.ExcelImportLog;
import com.easywing.platform.scm.item.entity.ItemSkc;
import com.easywing.platform.scm.item.mapper.ExcelImportLogMapper;
import com.easywing.platform.scm.item.service.ItemImportService;
import com.easywing.platform.scm.item.service.ItemSkcService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 商品批量导入 服务实现
 * <p>
 * 先校验后入库：逐行校验款号唯一/必填/价格规则，失败行返回行号与原因，并记录导入日志。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemImportServiceImpl implements ItemImportService {

    private static final long MAX_SIZE = 10 * 1024 * 1024L;

    private final ItemSkcService itemSkcService;
    private final ExcelImportLogMapper importLogMapper;

    public ItemImportServiceImpl(ItemSkcService itemSkcService, ExcelImportLogMapper importLogMapper) {
        this.itemSkcService = itemSkcService;
        this.importLogMapper = importLogMapper;
    }

    @Override
    public ImportResult importExcel(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".xlsx")) {
            throw new BizException(ErrorCode.INVALID_FORMAT, "仅支持 .xlsx 文件");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "文件大小不可超过 10MB");
        }

        List<ItemExcelRow> rows;
        try {
            rows = EasyExcel.read(file.getInputStream())
                    .head(ItemExcelRow.class)
                    .sheet()
                    .doReadSync();
        } catch (Exception ex) {
            throw new BizException(ErrorCode.INVALID_FORMAT, "Excel 解析失败: " + ex.getMessage());
        }

        int success = 0;
        List<ImportResult.ImportError> errors = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            ItemExcelRow row = rows.get(i);
            int rowNum = i + 2; // 第 1 行为表头
            try {
                ItemSkc entity = new ItemSkc();
                entity.setItemSkc(
                        row.getItemSkc() == null ? null : row.getItemSkc().trim());
                entity.setItemName(row.getItemName());
                entity.setSItemClass(row.getSItemClass());
                entity.setPoYear(row.getPoYear());
                entity.setSeasonMidAttr(row.getSeasonMidAttr());
                entity.setTagPrice(row.getTagPrice());
                entity.setStandardPrice(row.getStandardPrice());
                entity.setOnePrice(row.getOnePrice());
                // save 内部做款号唯一、必填、价格规则校验
                itemSkcService.save(entity);
                success++;
            } catch (Exception ex) {
                errors.add(new ImportResult.ImportError(rowNum, ex.getMessage()));
            }
        }

        recordLog(filename, rows.size(), success, errors.size());
        return new ImportResult(rows.size(), success, rows.size() - success, errors);
    }

    @Override
    public byte[] buildTemplate() {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        EasyExcel.write(out, ItemExcelRow.class).sheet("商品导入").doWrite(List.of());
        return out.toByteArray();
    }

    private void recordLog(String filename, int total, int success, int failed) {
        ExcelImportLog log = new ExcelImportLog();
        log.setImportType("ITEM");
        log.setImportName("商品批量导入");
        log.setFileName(filename);
        log.setImportQty(total);
        log.setModifyCount(success);
        log.setIgnoreCount(failed);
        log.setIsSuccess(failed == 0);
        log.setResult(failed == 0 ? "成功" : "部分成功");
        log.setCreatedOn(LocalDateTime.now());
        importLogMapper.insert(log);
    }
}
