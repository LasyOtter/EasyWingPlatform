package com.easywing.platform.scm.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import com.easywing.platform.scm.system.entity.MessageSendLog;
import com.easywing.platform.scm.system.entity.Notice;
import com.easywing.platform.scm.system.entity.ReportSchedule;
import com.easywing.platform.scm.system.entity.ReportTemplate;
import com.easywing.platform.scm.system.mapper.MessageChannelConfigMapper;
import com.easywing.platform.scm.system.mapper.MessageSendLogMapper;
import com.easywing.platform.scm.system.mapper.NoticeMapper;
import com.easywing.platform.scm.system.mapper.ReportScheduleMapper;
import com.easywing.platform.scm.system.service.MessageChannelService;
import com.easywing.platform.scm.system.service.ReportCenterService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 报表模板中心 + 消息推送渠道 端到端测试（扩展需求 8/9）
 * <p>
 * 覆盖 PRD 四项验收：①建模板并配字段、重名拒绝；②定时任务按周期执行并送达；
 * ③停用模板后任务不再自动执行；④手动触发立即生成并返回结果。
 * 另验证密钥脱敏、渠道测试/启用、发送日志与重试。夹具以 {@code rc-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class ReportCenterE2ETest {

    private static final String P = "rc-";

    @Autowired
    private ReportCenterService reportCenter;
    @Autowired
    private MessageChannelService channelService;
    @Autowired
    private ReportScheduleMapper scheduleMapper;
    @Autowired
    private MessageChannelConfigMapper channelMapper;
    @Autowired
    private MessageSendLogMapper logMapper;
    @Autowired
    private NoticeMapper noticeMapper;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    private String channelAccount;

    @BeforeEach
    void setUp() {
        clean();
        channelAccount = uid();
    }

    @AfterEach
    void clean() {
        scheduleMapper.delete(new LambdaQueryWrapper<ReportSchedule>()
                .likeRight(ReportSchedule::getScheduleName, P));
        reportCenter.lambdaUpdate().likeRight(ReportTemplate::getTemplateName, P).remove();
        channelMapper.delete(new LambdaQueryWrapper<MessageChannelConfig>()
                .likeRight(MessageChannelConfig::getAccount, P)
                .or().like(MessageChannelConfig::getAccount, "127.0.0.1:1")
                .or().eq(MessageChannelConfig::getAccount, "not-a-webhook-url"));
        logMapper.delete(new LambdaQueryWrapper<MessageSendLog>()
                .likeRight(MessageSendLog::getReceiver, P));
        noticeMapper.delete(new LambdaQueryWrapper<Notice>()
                .likeRight(Notice::getNoticeTitle, P));
    }

    /** 建一个启用态模板（含字段配置） */
    private ReportTemplate enabledTemplate(String name) {
        ReportTemplate t = new ReportTemplate();
        t.setTemplateName(P + name);
        t.setReportType("INVENTORY");
        t.setDataSource("inventory-summary");
        t.setFieldConfig("[{\"field\":\"key\",\"label\":\"维度\"},{\"field\":\"endQty\",\"label\":\"期末\"}]");
        return reportCenter.saveTemplate(t);
    }

    /** 创建并启用一个渠道（仅用于 STATION：无需真实外部网关即可通过测试） */
    private MessageChannelConfig enabledChannel(String type) {
        MessageChannelConfig c = new MessageChannelConfig();
        c.setChannelType(type);
        c.setAccount(channelAccount + "-" + type.toLowerCase());
        c.setSecretKey("SK-1234567890");
        MessageChannelConfig saved = channelService.saveChannel(c);
        channelService.enableChannel(saved.getId());
        return saved;
    }

    // ---------------------------------------------------------------- 验收 1

    @Test
    @DisplayName("验收1：新建模板并配置字段；重名拒绝；无字段禁止启用")
    void templateBasics() {
        ReportTemplate t = enabledTemplate("TPL-A");
        assertNotNull(t.getId());
        assertNotNull(t.getTemplateCode(), "模板编码应自动生成");
        assertEquals("DRAFT", t.getStatus(), "默认草稿");

        // 重名
        ReportTemplate dup = new ReportTemplate();
        dup.setTemplateName(P + "TPL-A");
        dup.setReportType("INVENTORY");
        dup.setDataSource("inventory-summary");
        BizException e = assertThrows(BizException.class, () -> reportCenter.saveTemplate(dup));
        assertTrue(e.getMessage().contains("模板名称已存在"));

        // 无字段禁止启用
        ReportTemplate empty = new ReportTemplate();
        empty.setTemplateName(P + "TPL-EMPTY");
        empty.setReportType("INVENTORY");
        empty.setDataSource("inventory-summary");
        ReportTemplate saved = reportCenter.saveTemplate(empty);
        BizException noField = assertThrows(BizException.class, () -> reportCenter.enableTemplate(saved.getId()));
        assertTrue(noField.getMessage().contains("字段"));

        // 配了字段后可启用
        reportCenter.enableTemplate(t.getId());
        assertEquals("ENABLED", reportCenter.getById(t.getId()).getStatus());
    }

    @Test
    @DisplayName("字段须属于所选数据源；未知数据源拒绝")
    void fieldValidation() {
        ReportTemplate bad = new ReportTemplate();
        bad.setTemplateName(P + "TPL-BAD");
        bad.setReportType("INVENTORY");
        bad.setDataSource("inventory-summary");
        bad.setFieldConfig("[{\"field\":\"notExist\",\"label\":\"不存在\"}]");
        BizException e = assertThrows(BizException.class, () -> reportCenter.saveTemplate(bad));
        assertTrue(e.getMessage().contains("不属于数据源"));

        ReportTemplate noDs = new ReportTemplate();
        noDs.setTemplateName(P + "TPL-NODS");
        noDs.setReportType("INVENTORY");
        noDs.setDataSource("nope");
        assertThrows(BizException.class, () -> reportCenter.saveTemplate(noDs));
    }

    // ---------------------------------------------------------------- 验收 2 & 3

    @Test
    @DisplayName("验收2：定时任务触发后写发送日志并送达（站内通知落库）")
    void scheduleRunsAndDelivers() {
        ReportTemplate t = enabledTemplate("TPL-RUN");
        reportCenter.enableTemplate(t.getId());

        ReportSchedule s = new ReportSchedule();
        s.setScheduleName(P + "SCH-1");
        s.setTemplateId(t.getId());
        s.setCycleType("DAILY");
        s.setCycleConfig("{\"time\":\"02:00\"}");
        s.setReceiver(channelAccount);
        s.setSendType("STATION");
        ReportSchedule saved = reportCenter.saveSchedule(s);
        assertNotNull(saved.getNextRunDate(), "应计算下次执行时间");

        Map<String, Object> r = reportCenter.triggerSchedule(saved.getId(), true);
        assertEquals(true, r.get("executed"));
        assertNotNull(r.get("messageId"));
        assertEquals(true, ((Map<?, ?>) r.get("send")).get("success"));

        List<MessageSendLog> logs = channelService.listLogs("STATION", "SUCCESS", channelAccount, 10);
        assertFalse(logs.isEmpty(), "应写成功发送日志");
        assertNotNull(logs.get(0).getMessageId());

        // 站内通知落 SYS_Notice
        Long notices = noticeMapper.selectCount(new LambdaQueryWrapper<Notice>()
                .likeRight(Notice::getNoticeTitle, P));
        assertTrue(notices != null && notices > 0, "站内应落 SYS_Notice");

        // 上次执行时间已更新
        ReportSchedule after = scheduleMapper.selectById(saved.getId());
        assertNotNull(after.getLastRunDate());
    }

    @Test
    @DisplayName("验收3：停用模板后关联任务一并暂停，且不能再自动执行")
    void disableTemplatePausesSchedules() {
        ReportTemplate t = enabledTemplate("TPL-PAUSE");
        reportCenter.enableTemplate(t.getId());

        ReportSchedule s = new ReportSchedule();
        s.setScheduleName(P + "SCH-2");
        s.setTemplateId(t.getId());
        s.setCycleType("DAILY");
        s.setReceiver(channelAccount);
        s.setSendType("STATION");
        ReportSchedule saved = reportCenter.saveSchedule(s);
        assertEquals("ENABLED", scheduleMapper.selectById(saved.getId()).getStatus());

        reportCenter.disableTemplate(t.getId());

        ReportSchedule paused = scheduleMapper.selectById(saved.getId());
        assertEquals("DISABLED", paused.getStatus(), "模板停用应暂停关联任务");
        assertEquals(null, paused.getNextRunDate(), "暂停后清空下次执行时间");

        // 自动执行（非手工）时应跳过
        Map<String, Object> r = reportCenter.triggerSchedule(saved.getId(), false);
        assertEquals(false, r.get("executed"));
    }

    @Test
    @DisplayName("验收4：手动触发返回生成结果；模板停用时手动触发被拒绝")
    void manualTrigger() {
        ReportTemplate t = enabledTemplate("TPL-MANUAL");
        reportCenter.enableTemplate(t.getId());
        ReportSchedule s = new ReportSchedule();
        s.setScheduleName(P + "SCH-3");
        s.setTemplateId(t.getId());
        s.setCycleType("ONCE");
        s.setCycleConfig("{\"date\":\"" + LocalDate.now().plusDays(1) + "\",\"time\":\"09:30\"}");
        s.setReceiver(channelAccount);
        s.setSendType("STATION");
        ReportSchedule saved = reportCenter.saveSchedule(s);

        Map<String, Object> r = reportCenter.triggerSchedule(saved.getId(), true);
        assertEquals(true, r.get("executed"));
        assertTrue(((Number) r.get("contentLength")).intValue() > 0);

        reportCenter.disableTemplate(t.getId());
        BizException e = assertThrows(BizException.class,
                () -> reportCenter.triggerSchedule(saved.getId(), true));
        assertTrue(e.getMessage().contains("模板未启用"));
    }

    @Test
    @DisplayName("任务校验：须关联已启用模板，接收人/周期/发送方式必填")
    void scheduleValidation() {
        ReportTemplate draft = enabledTemplate("TPL-DRAFT"); // 仍为草稿
        ReportSchedule s = new ReportSchedule();
        s.setScheduleName(P + "SCH-BAD");
        s.setTemplateId(draft.getId());
        s.setCycleType("DAILY");
        s.setReceiver(channelAccount);
        s.setSendType("STATION");
        BizException notEnabled = assertThrows(BizException.class, () -> reportCenter.saveSchedule(s));
        assertTrue(notEnabled.getMessage().contains("模板未启用"));

        ReportTemplate t = enabledTemplate("TPL-OK");
        reportCenter.enableTemplate(t.getId());
        ReportSchedule noReceiver = new ReportSchedule();
        noReceiver.setScheduleName(P + "SCH-NO-RECEIVER");
        noReceiver.setTemplateId(t.getId());
        noReceiver.setCycleType("DAILY");
        noReceiver.setSendType("STATION");
        BizException e = assertThrows(BizException.class, () -> reportCenter.saveSchedule(noReceiver));
        assertTrue(e.getMessage().contains("接收人必填"));

        ReportSchedule badCycle = new ReportSchedule();
        badCycle.setScheduleName(P + "SCH-BAD-CYCLE");
        badCycle.setTemplateId(t.getId());
        badCycle.setCycleType("YEARLY");
        badCycle.setReceiver(channelAccount);
        badCycle.setSendType("STATION");
        assertThrows(BizException.class, () -> reportCenter.saveSchedule(badCycle));
    }

    @Test
    @DisplayName("周期计算：日/周/月/一次性均得到未来时间")
    void nextRunCalculation() {
        LocalDateTime from = LocalDateTime.of(2026, 12, 12, 10, 0);
        // 日：今日 02:00 已过 → 次日 02:00
        assertEquals(LocalDateTime.of(2026, 12, 13, 2, 0),
                reportCenter.nextRun("DAILY", "{\"time\":\"02:00\"}", from));
        // 日：今日 18:00 未到 → 今日 18:00
        assertEquals(LocalDateTime.of(2026, 12, 12, 18, 0),
                reportCenter.nextRun("DAILY", "{\"time\":\"18:00\"}", from));
        // 周：下个周一 09:00（2026-12-12 为周六）
        assertEquals(LocalDateTime.of(2026, 12, 14, 9, 0),
                reportCenter.nextRun("WEEKLY", "{\"dayOfWeek\":\"MONDAY\",\"time\":\"09:00\"}", from));
        // 月：每月 15 日
        assertEquals(LocalDateTime.of(2026, 12, 15, 8, 0),
                reportCenter.nextRun("MONTHLY", "{\"dayOfMonth\":15,\"time\":\"08:00\"}", from));
        // 一次性未来
        assertEquals(LocalDateTime.of(2026, 12, 20, 9, 0),
                reportCenter.nextRun("ONCE", "{\"date\":\"2026-12-20\",\"time\":\"09:00\"}", from));
        // 一次性过去 → null
        assertEquals(null,
                reportCenter.nextRun("ONCE", "{\"date\":\"2026-12-01\",\"time\":\"09:00\"}", from));
    }

    // ---------------------------------------------------------------- 消息渠道

    @Test
    @DisplayName("渠道：密钥脱敏、同类型同账号唯一、测试通过方可启用")
    void channelGuards() {
        MessageChannelConfig c = new MessageChannelConfig();
        c.setChannelType("EMAIL");
        c.setAccount(channelAccount);
        c.setSecretKey("SECRET-ABCDEFG");
        MessageChannelConfig saved = channelService.saveChannel(c);

        // 脱敏
        Object masked = channelService.listChannels().stream()
                .filter(x -> saved.getId().equals(x.get("id")))
                .findFirst().orElseThrow().get("secretKey");
        assertTrue(String.valueOf(masked).contains("****"), "密钥应脱敏");
        assertFalse(String.valueOf(masked).contains("ABCDEFG"));

        // 同类型同账号唯一
        MessageChannelConfig dup = new MessageChannelConfig();
        dup.setChannelType("EMAIL");
        dup.setAccount(channelAccount);
        dup.setSecretKey("X");
        assertThrows(BizException.class, () -> channelService.saveChannel(dup));

        // EMAIL 已接入真实 SMTP：占位主机不可达，测试应失败并禁止启用（证明连接真实发生）
        Map<String, Object> test = channelService.testChannel(saved.getId());
        assertEquals(false, test.get("success"), "虚构 SMTP 主机不可达，测试应失败");
        assertTrue(String.valueOf(test.get("reason")).contains("测试发送失败"));
        BizException cannotEnable = assertThrows(BizException.class,
                () -> channelService.enableChannel(saved.getId()));
        assertTrue(cannotEnable.getMessage().contains("禁止启用"));
        assertEquals("DISABLED", channelMapper.selectById(saved.getId()).getStatus());

        // 站内渠道无需真实网关，可正常启用（正例）
        MessageChannelConfig station = new MessageChannelConfig();
        station.setChannelType("STATION");
        station.setAccount(channelAccount + "-station");
        station.setSecretKey("N/A");
        MessageChannelConfig savedStation = channelService.saveChannel(station);
        assertEquals(true, channelService.testChannel(savedStation.getId()).get("success"));
        channelService.enableChannel(savedStation.getId());
        assertEquals("ENABLED", channelMapper.selectById(savedStation.getId()).getStatus());
    }

    @Test
    @DisplayName("发送：未配置渠道记失败并可重试，连续失败标记需人工处理")
    void sendAndRetry() {
        // 未配置 SMS 渠道 → 发送失败并留日志
        Map<String, Object> r = channelService.send("SMS", channelAccount, "内容", "MSG-1", "报表");
        assertEquals(false, r.get("success"));
        assertTrue(String.valueOf(r.get("reason")).contains("渠道未配置"));

        String logId = (String) r.get("logId");
        assertNotNull(logId);

        // 重试仍失败；累计到阈值后转 MANUAL
        channelService.retry(logId);
        channelService.retry(logId);
        Map<String, Object> last = channelService.retry(logId);
        assertEquals("MANUAL", last.get("status"), "连续失败达阈值应标记需人工处理");

        // 配置 SMS 渠道（本地不可达地址 → 测试发送失败，禁止启用，符合"测试通过方可启用"语义）
        MessageChannelConfig sms = new MessageChannelConfig();
        sms.setChannelType("SMS");
        sms.setAccount("http://127.0.0.1:1/send?phone={mobile}&msg={content}");
        sms.setSecretKey("SK-9999");
        MessageChannelConfig saved = channelService.saveChannel(sms);
        BizException cannotEnable = assertThrows(BizException.class,
                () -> channelService.enableChannel(saved.getId()));
        assertTrue(cannotEnable.getMessage().contains("禁止启用"));
        assertEquals("DISABLED", channelMapper.selectById(saved.getId()).getStatus());
    }

    @Test
    @DisplayName("微信/钉钉：未配置 Webhook 时投递失败并留日志，不误判成功")
    void imChannelsFailWithoutWebhook() {
        // 账号留空直接保存会因必填被拒，故先建再模拟 Webhook 非法
        for (String type : List.of("WECHAT", "DINGTALK")) {
            MessageChannelConfig c = new MessageChannelConfig();
            c.setChannelType(type);
            c.setAccount("not-a-webhook-url");
            // 渠道表要求密钥必填；微信投递器实际不使用该字段，传占位值
            c.setSecretKey(type.equals("DINGTALK") ? "SEC-test" : "N/A");
            MessageChannelConfig saved = channelService.saveChannel(c);

            // 投递（非 http 地址 → 真实 RestClient 调用会失败，但不能误报成功）
            Map<String, Object> r = channelService.send(type, channelAccount, "内容", "MSG-" + type, "报表");
            assertEquals(false, r.get("success"), type + " 非法 Webhook 不应判成功");
            assertNotNull(r.get("reason"));

            MessageSendLog log = logMapper.selectById((String) r.get("logId"));
            assertEquals("FAILED", log.getStatus());
            channelService.deleteChannel(saved.getId());
        }
    }

    @Test
    @DisplayName("停用模板时被任务引用则不可删除；启用中渠道不可删除")
    void deleteGuards() {
        ReportTemplate t = enabledTemplate("TPL-DEL");
        reportCenter.enableTemplate(t.getId());
        ReportSchedule s = new ReportSchedule();
        s.setScheduleName(P + "SCH-DEL");
        s.setTemplateId(t.getId());
        s.setCycleType("DAILY");
        s.setReceiver(channelAccount);
        s.setSendType("STATION");
        reportCenter.saveSchedule(s);

        reportCenter.disableTemplate(t.getId());
        BizException used = assertThrows(BizException.class, () -> reportCenter.deleteTemplate(t.getId()));
        assertTrue(used.getMessage().contains("已被定时任务引用"));

        // 用 STATION 渠道（无需真实网关即可启用），验证"启用中不可删除"
        MessageChannelConfig ch = enabledChannel("STATION");
        BizException chDel = assertThrows(BizException.class, () -> channelService.deleteChannel(ch.getId()));
        assertTrue(chDel.getMessage().contains("启用中"));
    }
}
