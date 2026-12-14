package com.easywing.platform.scm.item.service;

import com.easywing.platform.scm.item.dto.ImportResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 商品批量导入 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ItemImportService {

    /**
     * 导入商品 Excel（先校验后入库，返回成功/失败统计与错误明细）
     */
    ImportResult importExcel(MultipartFile file);

    /**
     * 生成商品导入模板（.xlsx，仅表头）。
     */
    byte[] buildTemplate();
}
