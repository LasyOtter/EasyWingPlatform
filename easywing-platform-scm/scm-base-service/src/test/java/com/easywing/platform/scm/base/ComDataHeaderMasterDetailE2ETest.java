package com.easywing.platform.scm.base;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.base.entity.ComDataHeader;
import com.easywing.platform.scm.base.service.ComDataHeaderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通用数据字典 主从维护 端到端测试（Task 8）
 * <p>
 * 单表以 `HeadCode` 建立主从：类型（头）的 Code → 明细的 HeadCode。
 * 验证：类型编码唯一、明细归属校验、类型下有明细禁止删除、改码同步明细关联。
 * 夹具以 {@code cdh-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class ComDataHeaderMasterDetailE2ETest {

    private static final String P = "cdh-";

    @Autowired
    private ComDataHeaderService service;

    @BeforeEach
    @AfterEach
    void clean() {
        service.lambdaUpdate().likeRight(ComDataHeader::getCode, P).remove();
        service.lambdaUpdate().likeRight(ComDataHeader::getHeadCode, P).remove();
    }

    private static String code(String suffix) {
        return P + suffix + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    private ComDataHeader newType(String code) {
        ComDataHeader t = new ComDataHeader();
        t.setCode(code);
        t.setName("类型-" + code);
        t.setCategory("TEST");
        t.setRankNo(1);
        return service.createType(t);
    }

    private ComDataHeader newItem(String headCode, String name, int rank) {
        ComDataHeader i = new ComDataHeader();
        i.setName(name);
        i.setCode(name.toLowerCase());
        i.setRankNo(rank);
        return service.saveItem(headCode, i);
    }

    @Test
    @DisplayName("创建类型与明细：类型列表含明细数量，明细按排序返回")
    void createTypeAndItems() {
        String code = code("color");
        ComDataHeader type = newType(code);
        assertNotNull(type.getHeadId());
        assertEquals(code, type.getCode());
        assertTrue(type.getIsEnabled(), "类型默认启用");

        newItem(code, "红色", 2);
        newItem(code, "蓝色", 1);

        List<ComDataHeader> items = service.listItems(code);
        assertEquals(2, items.size());
        assertEquals("蓝色", items.get(0).getName(), "应按 RankNo 升序");

        List<Map<String, Object>> types = service.listTypes();
        Map<String, Object> found = types.stream()
                .filter(m -> code.equals(m.get("code"))).findFirst().orElseThrow();
        assertEquals(2L, ((Number) found.get("itemCount")).longValue());
    }

    @Test
    @DisplayName("类型编码唯一：重复创建被拒")
    void typeCodeUnique() {
        String code = code("dup");
        newType(code);

        ComDataHeader again = new ComDataHeader();
        again.setCode(code);
        again.setName("重复类型");
        BizException e = assertThrows(BizException.class, () -> service.createType(again));
        assertTrue(e.getMessage().contains("编码已存在"));
    }

    @Test
    @DisplayName("明细的 HeadCode 必须指向已存在类型")
    void itemRequiresExistingType() {
        ComDataHeader i = new ComDataHeader();
        i.setName("孤儿明细");
        BizException e = assertThrows(BizException.class,
                () -> service.saveItem(code("not-exist"), i));
        assertTrue(e.getMessage().contains("字典类型不存在"));
    }

    @Test
    @DisplayName("类型下有明细时禁止删除；清空明细后可删除")
    void deleteTypeGuardedByItems() {
        String code = code("guard");
        ComDataHeader type = newType(code);
        ComDataHeader item = newItem(code, "明细A", 1);

        BizException e = assertThrows(BizException.class, () -> service.deleteType(type.getHeadId()));
        assertTrue(e.getMessage().contains("仍有 1 条明细"));

        service.deleteItem(item.getHeadId());
        service.deleteType(type.getHeadId());
        assertEquals(null, service.getById(type.getHeadId()), "清空明细后应可删除类型");

        List<Map<String, Object>> types = service.listTypes();
        assertFalse(types.stream().anyMatch(m -> code.equals(m.get("code"))));
    }

    @Test
    @DisplayName("类型编码变更时同步明细 HeadCode，主从不断链")
    void renameTypeSyncsItems() {
        String oldCode = code("old");
        String newCode = code("new");
        ComDataHeader type = newType(oldCode);
        newItem(oldCode, "明细X", 1);

        ComDataHeader patch = new ComDataHeader();
        patch.setCode(newCode);
        patch.setName("类型改名");
        service.updateType(type.getHeadId(), patch);

        assertEquals(1, service.listItems(newCode).size(), "明细应挂到新编码下");
        assertEquals(0, service.listItems(oldCode).size(), "旧编码下应无明细");
    }

    @Test
    @DisplayName("类型（头）记录不能走明细删除端点")
    void cannotDeleteTypeAsItem() {
        ComDataHeader type = newType(code("asitem"));
        BizException e = assertThrows(BizException.class, () -> service.deleteItem(type.getHeadId()));
        assertTrue(e.getMessage().contains("字典类型（头）"));
    }

    @Test
    @DisplayName("明细名称必填；更新明细时校验归属")
    void itemValidations() {
        String code = code("valid");
        newType(code);

        ComDataHeader noName = new ComDataHeader();
        assertThrows(BizException.class, () -> service.saveItem(code, noName));

        // 明细归属另一类型时拒绝跨类型更新
        String other = code("other");
        newType(other);
        ComDataHeader item = newItem(code, "归属测试", 1);

        ComDataHeader patch = new ComDataHeader();
        patch.setHeadId(item.getHeadId());
        patch.setName("改名");
        BizException e = assertThrows(BizException.class, () -> service.saveItem(other, patch));
        assertTrue(e.getMessage().contains("不属于该字典类型"));
    }

    @Test
    @DisplayName("类型列表只返回头记录，不含明细")
    void typesExcludeItems() {
        String code = code("scope");
        newType(code);
        newItem(code, "明细1", 1);
        newItem(code, "明细2", 2);

        List<Map<String, Object>> types = service.listTypes();
        long cnt = types.stream().filter(m -> code.equals(m.get("code"))).count();
        assertEquals(1, cnt, "同名编码只应作为头出现一次（明细 HeadCode 非空，不计入类型）");
    }
}
