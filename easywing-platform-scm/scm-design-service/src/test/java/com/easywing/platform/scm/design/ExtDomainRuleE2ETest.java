package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.design.controller.ItemTechTplHeaderController;
import com.easywing.platform.scm.design.entity.ItemProcData;
import com.easywing.platform.scm.design.entity.ItemProcGrade;
import com.easywing.platform.scm.design.entity.ItemProcTplHeader;
import com.easywing.platform.scm.design.entity.ItemProcTplLine;
import com.easywing.platform.scm.design.entity.ItemStyleTypeData;
import com.easywing.platform.scm.design.entity.ItemTechTplHeader;
import com.easywing.platform.scm.design.entity.ItemTechTplLine;
import com.easywing.platform.scm.design.service.ItemProcDataService;
import com.easywing.platform.scm.design.service.ItemProcGradeService;
import com.easywing.platform.scm.design.service.ItemProcTplHeaderService;
import com.easywing.platform.scm.design.service.ItemProcTplLineService;
import com.easywing.platform.scm.design.service.ItemStyleTypeDataService;
import com.easywing.platform.scm.design.service.ItemTechTplHeaderService;
import com.easywing.platform.scm.design.service.ItemTechTplLineService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * EXT 域（工序档案/工序等级/品类描述/工序模板/工艺模板）端到端测试。
 * <p>移植原 EXT 控制器的唯一性规则与模板主从约束。
 */
@SpringBootTest
class ExtDomainRuleE2ETest {

    private static final String P = "ext-";

    @Autowired private ItemProcDataService procDataService;
    @Autowired private ItemProcGradeService procGradeService;
    @Autowired private ItemStyleTypeDataService styleTypeDataService;
    @Autowired private ItemProcTplHeaderService procTplHeaderService;
    @Autowired private ItemProcTplLineService procTplLineService;
    @Autowired private ItemTechTplHeaderService techTplHeaderService;
    @Autowired private ItemTechTplLineService techTplLineService;
    @Autowired private ItemTechTplHeaderController techTplController;
    @Autowired private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        // 主键为自动 UUID，必须按业务字段前缀清理（不能按 Id 前缀）
        jdbc.update("DELETE FROM EXT_ItemProcTplLine WHERE HeadId IN "
                + "(SELECT HeadId FROM EXT_ItemProcTplHeader WHERE TplName LIKE ?)", P + "%");
        jdbc.update("DELETE FROM EXT_ItemProcTplHeader WHERE TplName LIKE ?", P + "%");
        jdbc.update("DELETE FROM EXT_ItemTechTplLine WHERE HeadId IN "
                + "(SELECT HeadId FROM EXT_ItemTechTplHeader WHERE TplName LIKE ?)", P + "%");
        jdbc.update("DELETE FROM EXT_ItemTechTplHeader WHERE TplName LIKE ?", P + "%");
        jdbc.update("DELETE FROM EXT_ItemProcData WHERE ProcCode LIKE ? OR ProcName LIKE ? OR ProcDesc LIKE ?",
                P + "%", P + "%", P + "%");
        jdbc.update("DELETE FROM EXT_ItemProcGrade WHERE ProcGrade LIKE ?", P + "%");
        jdbc.update("DELETE FROM EXT_ItemStyleTypeData WHERE StyleType LIKE ?", P + "%");
    }

    private ItemProcGrade grade(String name) {
        ItemProcGrade g = new ItemProcGrade();
        g.setProcGrade(name);
        g.setHourlySalary(30.0);
        procGradeService.save(g);
        return g;
    }

    private ItemStyleTypeData styleData(String code) {
        ItemStyleTypeData s = new ItemStyleTypeData();
        s.setStyleType(code);
        s.setStyleTypeDesc(P + "描述" + code);
        styleTypeDataService.save(s);
        return s;
    }

    @Test
    @DisplayName("工序档案：编码唯一、描述唯一、名称必填、工时非负")
    void procDataRules() {
        ItemProcData d = new ItemProcData();
        d.setProcName(P + "车缝");
        d.setProcCode(P + "C001");
        d.setProcDesc(P + "车缝描述");
        d.setTaskTime(100.0);
        procDataService.save(d);

        ItemProcData dupCode = new ItemProcData();
        dupCode.setProcName(P + "其他");
        dupCode.setProcCode(P + "C001");
        BizException e1 = assertThrows(BizException.class, () -> procDataService.save(dupCode));
        assertTrue(e1.getMessage().contains("工序编码"));

        ItemProcData dupDesc = new ItemProcData();
        dupDesc.setProcName(P + "其他2");
        dupDesc.setProcDesc(P + "车缝描述");
        BizException e2 = assertThrows(BizException.class, () -> procDataService.save(dupDesc));
        assertTrue(e2.getMessage().contains("工序描述"));

        ItemProcData noName = new ItemProcData();
        noName.setProcCode(P + "C002");
        BizException e3 = assertThrows(BizException.class, () -> procDataService.save(noName));
        assertTrue(e3.getMessage().contains("工序名称"));

        ItemProcData neg = new ItemProcData();
        neg.setProcName(P + "负工时");
        neg.setTaskTime(-1.0);
        BizException e4 = assertThrows(BizException.class, () -> procDataService.save(neg));
        assertTrue(e4.getMessage().contains("标准工时"));
    }

    @Test
    @DisplayName("工序等级与品类描述：名称唯一")
    void gradeAndStyleDataRules() {
        grade(P + "A级");
        ItemProcGrade dup = new ItemProcGrade();
        dup.setProcGrade(P + "A级");
        assertThrows(BizException.class, () -> procGradeService.save(dup));

        styleData(P + "T恤");
        ItemStyleTypeData dupS = new ItemStyleTypeData();
        dupS.setStyleType(P + "T恤");
        assertThrows(BizException.class, () -> styleTypeDataService.save(dupS));
    }

    @Test
    @DisplayName("工序模板：品类必须存在、同品类模板名唯一、明细工序不可重复、删除级联明细")
    void procTplRules() {
        ItemProcTplHeader noCategory = new ItemProcTplHeader();
        noCategory.setStyleTypeDataId(uid());
        noCategory.setTplName(P + "模板X");
        BizException e0 = assertThrows(BizException.class, () -> procTplHeaderService.save(noCategory));
        assertTrue(e0.getMessage().contains("找不到该品类"));

        ItemStyleTypeData st = styleData(P + "衬衫");
        ItemProcTplHeader head = new ItemProcTplHeader();
        head.setStyleTypeDataId(st.getId());
        head.setTplName(P + "衬衫模板");
        procTplHeaderService.save(head);

        ItemProcTplHeader dupName = new ItemProcTplHeader();
        dupName.setStyleTypeDataId(st.getId());
        dupName.setTplName(P + "衬衫模板");
        BizException e1 = assertThrows(BizException.class, () -> procTplHeaderService.save(dupName));
        assertTrue(e1.getMessage().contains("已存在"));

        ItemProcData proc = new ItemProcData();
        proc.setProcName(P + "锁边");
        proc.setProcCode(P + "C900");
        procDataService.save(proc);

        ItemProcTplLine line = new ItemProcTplLine();
        line.setHeadId(head.getHeadId());
        line.setProcDataId(proc.getId());
        line.setRankNo(1);
        procTplLineService.save(line);

        ItemProcTplLine dupLine = new ItemProcTplLine();
        dupLine.setHeadId(head.getHeadId());
        dupLine.setProcDataId(proc.getId());
        BizException e2 = assertThrows(BizException.class, () -> procTplLineService.save(dupLine));
        assertTrue(e2.getMessage().contains("不可重复添加"));

        // 被模板引用的工序档案禁止删除
        BizException e3 = assertThrows(BizException.class, () -> procDataService.removeById(proc.getId()));
        assertTrue(e3.getMessage().contains("已被工序模板引用"));

        procTplHeaderService.removeById(head.getHeadId());
        assertEquals(0, procTplLineService.lambdaQuery()
                .eq(ItemProcTplLine::getHeadId, head.getHeadId()).count());
    }

    @Test
    @DisplayName("工艺模板：主从接口新增明细、重复工艺拒绝、删除级联")
    void techTplRules() {
        ItemStyleTypeData st = styleData(P + "外套");
        ItemTechTplHeader head = new ItemTechTplHeader();
        head.setStyleTypeDataId(st.getId());
        head.setTplName(P + "外套工艺模板");
        techTplHeaderService.save(head);

        ItemTechTplLine line = new ItemTechTplLine();
        line.setTechDataId(uid());
        line.setProcName(P + "整烫");
        line.setRankNo(1);
        techTplController.createLine(head.getHeadId(), line);

        ItemTechTplLine dup = new ItemTechTplLine();
        dup.setTechDataId(line.getTechDataId());
        BizException e = assertThrows(BizException.class,
                () -> techTplController.createLine(head.getHeadId(), dup));
        assertTrue(e.getMessage().contains("不可重复添加"));

        var list = techTplController.list(new com.easywing.platform.scm.common.api.PageQuery(), st.getId()).getData();
        assertEquals(1, list.getTotal());
        assertEquals(st.getStyleTypeDesc(), list.getRecords().get(0).get("styleTypeDesc"));
        assertEquals(1, ((Number) list.getRecords().get(0).get("lineCount")).intValue());

        techTplHeaderService.removeById(head.getHeadId());
        assertEquals(0, techTplLineService.lambdaQuery()
                .eq(ItemTechTplLine::getHeadId, head.getHeadId()).count());
    }
}
