package com.easywing.platform.scm.inventory.service;

import java.util.List;
import java.util.Map;

/**
 * 报表引擎 服务接口
 * <p>
 * 以 {@code Rpt_Definition} 的配置驱动查询：把命名参数 {@code :name} 编译为「?」占位，
 * 参数值统一走 {@code PreparedStatement} 绑定（杜绝拼接注入），
 * 再由引擎承担分页、排序白名单、合计行与 CSV 导出。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ReportEngineService {

    /**
     * 查询报表数据（分页）。
     *
     * @param defCode   报表编码
     * @param params    查询条件（键与 ParamSchema 的 name 对应）
     * @param page      页码，从 1 开始
     * @param size      每页条数
     * @param sortField 排序字段（须存在于 ColumnSchema，否则忽略）
     * @param sortOrder asc / desc
     * @return {@code records/total/page/size/summary/columns}
     */
    Map<String, Object> query(String defCode, Map<String, Object> params,
                              int page, int size, String sortField, String sortOrder);

    /**
     * 导出报表为 CSV（UTF-8 BOM，Excel 可直接打开）。
     *
     * @param maxRows 导出上限，防止误导出百万行拖垮服务
     */
    byte[] exportCsv(String defCode, Map<String, Object> params, int maxRows);

    /**
     * 导出报表为 Excel（.xlsx，表头取列配置中文名）。
     * <p>原系统报表页多为「导出 Excel」，CSV 在长数字（款号/条码）与公式注入上有隐患，
     * 因此提供真正的 xlsx 导出。
     *
     * @param maxRows 导出上限
     */
    byte[] exportExcel(String defCode, Map<String, Object> params, int maxRows);

    /**
     * 报表定义列表（可按域筛选，仅返回启用项）。
     */
    List<Map<String, Object>> listDefinitions(String domainCode);

    /**
     * 报表定义详情（含参数与列配置）。
     */
    Map<String, Object> getDefinition(String defCode);
}
