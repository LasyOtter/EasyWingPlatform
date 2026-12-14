package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.ItemPaper;
import com.easywing.platform.scm.item.mapper.ItemPaperMapper;
import com.easywing.platform.scm.item.service.ItemPaperService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 图纸 服务实现（原 {@code DS/ItemPaper}）
 * <p>移植原系统两条校验：
 * <ol>
 *   <li>大货款号（ItemSpu）必须存在（DS_ItemSkc 中存在该 SPU）</li>
 *   <li>大货款号唯一（原 _Add 只按 ItemSpu 判重，一个 SPU 一份图纸档案）</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPaperServiceImpl
        extends ServiceImpl<ItemPaperMapper, ItemPaper>
        implements ItemPaperService {

    private final JdbcTemplate jdbc;

    public ItemPaperServiceImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean save(ItemPaper entity) {
        validate(entity, null);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemPaper entity) {
        validate(entity, entity.getId());
        return super.updateById(entity);
    }

    private void validate(ItemPaper e, String selfId) {
        if (!StringUtils.hasText(e.getItemSpu())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "大货款号(ItemSpu)必填");
        }
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DS_ItemSkc WHERE ItemSpu = ?", Integer.class, e.getItemSpu());
        if (n == null || n == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "您输入的大货款号不存在，请确认后再填写！");
        }
        LambdaQueryWrapper<ItemPaper> q = new LambdaQueryWrapper<>();
        q.eq(ItemPaper::getItemSpu, e.getItemSpu());
        if (StringUtils.hasText(selfId)) {
            q.ne(ItemPaper::getId, selfId);
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format("大货款号【%s】已存在不可以重复添加！", e.getItemSpu()));
        }
    }

    /** 列表回填款号名称与颜色（原 _Data 口径） */
    public List<Map<String, Object>> listWithDetail() {
        return jdbc.queryForList("""
                SELECT p.Id AS id, p.ItemSpu AS itemSpu, p.ColorId AS colorId,
                       c.Name AS colorName, c.Code AS colorCode,
                       p.ItemPaperFilePath AS itemPaperFilePath, p.ItemPaperFileName AS itemPaperFileName,
                       (SELECT skc.ItemName FROM DS_ItemSkc skc WHERE skc.ItemSpu = p.ItemSpu LIMIT 1) AS itemName,
                       p.Remark AS remark, p.CreateBy AS createBy, p.CreateDate AS createDate
                  FROM DS_ItemPaper p
                  LEFT JOIN BASE_Color c ON c.Id = p.ColorId
                 ORDER BY p.CreateDate DESC
                """);
    }
}
