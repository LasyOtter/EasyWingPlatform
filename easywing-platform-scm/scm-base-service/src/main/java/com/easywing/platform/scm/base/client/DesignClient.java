package com.easywing.platform.scm.base.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 设计服务 客户端（DS_Design）
 * <p>
 * 供款式管理（Task 22）停用款式类型前校验是否存在关联设计档案。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(contextId = "designClient", name = "scm-design-service", url = "${scm.services.design-url}", fallbackFactory = DesignClientFallbackFactory.class)
public interface DesignClient {

    /** 按款式类型过滤设计档案列表（styleTypeId 映射 DS_Design.StyleType1） */
    @GetMapping("/api/v1/designs")
    Result<Object> listByStyleType(@RequestParam("styleTypeId") String styleTypeId,
                                   @RequestParam("page") long page,
                                   @RequestParam("size") long size);
}
