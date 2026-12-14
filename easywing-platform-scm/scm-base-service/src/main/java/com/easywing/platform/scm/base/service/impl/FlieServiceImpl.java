package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.Flie;
import com.easywing.platform.scm.base.mapper.FlieMapper;
import com.easywing.platform.scm.base.service.FlieService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Flie 服务实现（Task 31 文件中心）
 * <p>
 * 上传登记校验（类型白名单/大小上限/业务关联必填）、同名同源自动新版本、
 * 逻辑删除与版本历史；Att1 存文件字节数、Att2 存版本号。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class FlieServiceImpl extends ServiceImpl<FlieMapper, Flie> implements FlieService {

    /** 允许的扩展名白名单（图片/PDF/文档） */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "bmp", "webp",
            "pdf", "doc", "docx", "xls", "xlsx", "txt");

    /** 大小上限：20MB */
    private static final double MAX_SIZE_BYTES = 20.0 * 1024 * 1024;

    @Override
    public List<Flie> listActive(String sourceId, String sourceTable) {
        LambdaQueryWrapper<Flie> q = new LambdaQueryWrapper<>();
        q.ne(Flie::getIsDeleted, true);
        if (StringUtils.hasText(sourceId)) {
            q.eq(Flie::getSourceId, sourceId);
        }
        if (StringUtils.hasText(sourceTable)) {
            q.eq(Flie::getSourceTable, sourceTable);
        }
        q.orderByDesc(Flie::getCreateDate);
        return list(q);
    }

    @Override
    public Flie upload(Flie entity) {
        if (!StringUtils.hasText(entity.getFileName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "文件名称必填");
        }
        if (!StringUtils.hasText(entity.getFilePath())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "文件路径必填");
        }
        if (!StringUtils.hasText(entity.getSourceId())
                || !StringUtils.hasText(entity.getSourceTable())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER,
                    "文件必须关联业务对象（SourceId/SourceTable 必填）");
        }
        String extension = extensionOf(entity.getFileName());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BizException(ErrorCode.INVALID_PARAMETER,
                    "不支持的文件类型: " + extension + "，允许: 图片/PDF/文档");
        }
        if (entity.getAtt1() == null || entity.getAtt1() <= 0) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "文件大小（Att1，字节）必填且为正");
        }
        if (entity.getAtt1() > MAX_SIZE_BYTES) {
            throw new BizException(ErrorCode.INVALID_PARAMETER, "文件大小超过上限 20MB");
        }
        entity.setIsDeleted(false);
        // 同名同源：自动生成新版本（版本号从 1 递增）
        Flie latest = lambdaQuery()
                .eq(Flie::getFileName, entity.getFileName())
                .eq(Flie::getSourceId, entity.getSourceId())
                .orderByDesc(Flie::getAtt2)
                .last("LIMIT 1")
                .one();
        double nextVersion = latest != null && latest.getAtt2() != null
                ? latest.getAtt2() + 1 : 1.0;
        entity.setAtt2(nextVersion);
        save(entity);
        return entity;
    }

    @Override
    public void deleteLogically(String id) {
        Flie exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "文件不存在: " + id);
        }
        lambdaUpdate().eq(Flie::getId, id).set(Flie::getIsDeleted, true).update();
    }

    @Override
    public List<Flie> versions(String id) {
        Flie exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "文件不存在: " + id);
        }
        return lambdaQuery()
                .eq(Flie::getFileName, exist.getFileName())
                .eq(Flie::getSourceId, exist.getSourceId())
                .orderByDesc(Flie::getAtt2)
                .list();
    }

    /** 取扩展名（小写，无扩展名返回空串） */
    private String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
