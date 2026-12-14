package com.easywing.platform.scm.design;

import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.design.controller.DesignMfgSizeLineController;
import com.easywing.platform.scm.design.controller.SampleCutController;
import com.easywing.platform.scm.design.controller.SampleLoanController;
import com.easywing.platform.scm.design.controller.SamplePaperController;
import com.easywing.platform.scm.design.controller.SampleOrderController;
import com.easywing.platform.scm.design.controller.SampleReturnController;
import com.easywing.platform.scm.design.controller.DesignMfgSizeHeaderController;
import com.easywing.platform.scm.design.entity.DesignMfgSizeHeader;
import com.easywing.platform.scm.design.entity.DesignMfgSizeLine;
import com.easywing.platform.scm.design.entity.SampleOrder;
import com.easywing.platform.scm.design.entity.SampleCut;
import com.easywing.platform.scm.design.entity.SampleLoan;
import com.easywing.platform.scm.design.entity.SamplePaper;
import com.easywing.platform.scm.design.entity.SampleReturn;
import com.easywing.platform.scm.design.service.DesignMfgSizeHeaderService;
import com.easywing.platform.scm.design.service.DesignMfgSizeLineService;
import com.easywing.platform.scm.design.service.SampleOrderService;
import com.easywing.platform.scm.design.service.SampleCutService;
import com.easywing.platform.scm.design.service.SampleLoanService;
import com.easywing.platform.scm.design.service.SamplePaperService;
import com.easywing.platform.scm.design.service.SampleReturnService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 样衣工单子表按工单过滤 端到端测试。
 * <p>验证本批给纸样/裁剪等子表补的 {@code sampleOrderId} 过滤、外借/归还的 {@code sampleId} 过滤
 * 与工艺尺寸明细的 {@code headId} 过滤在真实库中只返回本工单记录。
 */
@SpringBootTest
class SampleSubTableFilterE2ETest {

    private static final String P = "ssf-";

    @Autowired private SamplePaperController paperController;
    @Autowired private SampleCutController cutController;
    @Autowired private SampleLoanController loanController;
    @Autowired private SampleReturnController returnController;
    @Autowired private DesignMfgSizeLineController sizeLineController;
    @Autowired private SampleOrderController orderController;
    @Autowired private DesignMfgSizeHeaderController headerController;
    @Autowired private SampleOrderService orderService;
    @Autowired private DesignMfgSizeHeaderService headerService;
    @Autowired private SamplePaperService paperService;
    @Autowired private SampleCutService cutService;
    @Autowired private SampleLoanService loanService;
    @Autowired private SampleReturnService returnService;
    @Autowired private DesignMfgSizeLineService sizeLineService;
    @Autowired private JdbcTemplate jdbc;

    private String orderA;
    private String orderB;
    private String sampleId;
    private String headId;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_SamplePaper WHERE SampleOrderId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_SampleCut WHERE SampleOrderId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_SampleLoan WHERE SampleId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_SampleReturn WHERE SampleId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_DesignMfgSizeLine WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_SampleOrder WHERE DsId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_DesignMfgSizeHeader WHERE DsId LIKE ?", P + "%");
    }

    private SamplePaper paper(String orderId, String user) {
        SamplePaper p = new SamplePaper();
        p.setSampleOrderId(orderId);
        p.setPaperUser(user);
        return p;
    }

    @Test
    @DisplayName("纸样/裁剪按 sampleOrderId 过滤、外借/归还按 sampleId 过滤、尺寸明细按 headId 过滤")
    void subTableFiltersReturnOnlyOwnRows() {
        orderA = uid();
        orderB = uid();
        sampleId = uid();
        headId = uid();

        paperService.save(paper(orderA, P + "甲"));
        paperService.save(paper(orderA, P + "乙"));
        paperService.save(paper(orderB, P + "丙"));

        SampleCut cut = new SampleCut();
        cut.setSampleOrderId(orderA);
        cut.setCutUser(P + "裁剪");
        cutService.save(cut);

        SampleLoan loan = new SampleLoan();
        loan.setSampleId(sampleId);
        loan.setLoanUser(P + "借出");
        loanService.save(loan);

        SampleReturn ret = new SampleReturn();
        ret.setSampleId(sampleId);
        ret.setReturnUser(P + "归还");
        returnService.save(ret);
        SampleReturn other = new SampleReturn();
        other.setSampleId(uid());
        other.setReturnUser(P + "他人");
        returnService.save(other);

        DesignMfgSizeLine line1 = new DesignMfgSizeLine();
        line1.setHeadId(headId);
        line1.setMeasurePart(P + "胸围");
        line1.setRankNo(2);
        sizeLineService.save(line1);
        DesignMfgSizeLine line2 = new DesignMfgSizeLine();
        line2.setHeadId(headId);
        line2.setMeasurePart(P + "衣长");
        line2.setRankNo(1);
        sizeLineService.save(line2);
        DesignMfgSizeLine lineOther = new DesignMfgSizeLine();
        lineOther.setHeadId(uid());
        lineOther.setMeasurePart(P + "他人尺寸");
        lineOther.setRankNo(1);
        sizeLineService.save(lineOther);

        PageQuery q = new PageQuery();
        q.setPage(1);
        q.setSize(20);

        assertEquals(2, paperController.list(q, orderA).getData().getTotal());
        assertEquals(1, paperController.list(q, orderB).getData().getTotal());
        assertEquals(3, paperController.list(q, null).getData().getTotal());
        assertEquals(1, cutController.list(q, orderA).getData().getTotal());
        assertEquals(0, cutController.list(q, orderB).getData().getTotal());
        assertEquals(1, loanController.list(q, sampleId).getData().getTotal());
        assertEquals(1, returnController.list(q, sampleId).getData().getTotal());

        var lines = sizeLineController.list(q, headId).getData();
        assertEquals(2, lines.getTotal());
        assertEquals(P + "衣长", lines.getRecords().get(0).getMeasurePart(), "明细应按 RankNo 升序");

        // 工单 / 工艺尺寸抬头按 dsId 过滤（前端搜索框的真实入参；用 Jdbc 直插避开设计存在校验）
        String dsA = uid();
        String dsB = uid();
        jdbc.update("INSERT INTO DS_SampleOrder (Id, DsId, OrderNum, CreateDate) VALUES (?, ?, ?, NOW())",
                orderA, dsA, P + "工单A");
        jdbc.update("INSERT INTO DS_SampleOrder (Id, DsId, OrderNum, CreateDate) VALUES (?, ?, ?, NOW())",
                orderB, dsB, P + "工单B");
        jdbc.update("INSERT INTO DS_DesignMfgSizeHeader (HeadId, DsId, CreateDate) VALUES (?, ?, NOW())",
                headId, dsA);
        jdbc.update("INSERT INTO DS_DesignMfgSizeHeader (HeadId, DsId, CreateDate) VALUES (?, ?, NOW())",
                uid(), dsB);
        assertEquals(1, orderController.list(q, dsA).getData().getTotal());
        assertEquals(1, headerController.list(q, dsA).getData().getTotal());
        assertEquals(1, orderController.list(q, dsB).getData().getTotal());
    }
}
