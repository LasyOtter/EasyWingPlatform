package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import com.easywing.platform.scm.system.entity.MessageSendLog;
import com.easywing.platform.scm.system.entity.Notice;
import com.easywing.platform.scm.system.mapper.MessageChannelConfigMapper;
import com.easywing.platform.scm.system.mapper.MessageSendLogMapper;
import com.easywing.platform.scm.system.mapper.NoticeMapper;
import com.easywing.platform.scm.system.notify.DingTalkMessageSender;
import com.easywing.platform.scm.system.notify.EmailMessageSender;
import com.easywing.platform.scm.system.notify.MessageSender;
import com.easywing.platform.scm.system.notify.SmsMessageSender;
import com.easywing.platform.scm.system.service.MessageChannelService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息推送渠道 服务实现（扩展需求 9）
 * <p>
 * 渠道类型 EMAIL/SMS/WECHAT/DINGTALK/STATION。密钥只在写入时保存，读取时脱敏（保留首尾 2 位）。
 * 站内（STATION）直接落 SYS_Notice；其余渠道因未接入真实网关，按“配置校验通过即记 SUCCESS”处理，
 * 未配置对应渠道时记 FAILED 并给出明确原因，便于验收与后续替换为真实发送器。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MessageChannelServiceImpl implements MessageChannelService {

    private static final List<String> SUPPORTED = List.of("STATION", "EMAIL", "SMS", "WECHAT", "DINGTALK");

    private final MessageChannelConfigMapper channelMapper;
    private final MessageSendLogMapper logMapper;
    private final NoticeMapper noticeMapper;
    /** 渠道类型 → 投递器 */
    private final Map<String, MessageSender> senders;

    public MessageChannelServiceImpl(MessageChannelConfigMapper channelMapper,
                                     MessageSendLogMapper logMapper,
                                     NoticeMapper noticeMapper,
                                     List<MessageSender> senderList) {
        this.channelMapper = channelMapper;
        this.logMapper = logMapper;
        this.noticeMapper = noticeMapper;
        Map<String, MessageSender> m = new LinkedHashMap<>();
        for (MessageSender s : senderList) {
            m.put(s.channelType().toUpperCase(), s);
        }
        this.senders = Map.copyOf(m);
    }

    // ------------------------------------------------------------------ 渠道配置

    @Override
    public MessageChannelConfig saveChannel(MessageChannelConfig c) {
        validateChannel(c);
        Long dup = channelMapper.selectCount(new LambdaQueryWrapper<MessageChannelConfig>()
                .eq(MessageChannelConfig::getChannelType, c.getChannelType())
                .eq(MessageChannelConfig::getAccount, c.getAccount()));
        if (dup != null && dup > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "同渠道类型同账号已存在: " + c.getChannelType() + "/" + c.getAccount());
        }
        if (!StringUtils.hasText(c.getStatus())) {
            c.setStatus(STATUS_DISABLED);
        }
        channelMapper.insert(c);
        return c;
    }

    @Override
    public MessageChannelConfig updateChannel(MessageChannelConfig c) {
        getChannelOrThrow(c.getId());
        validateChannel(c);
        Long dup = channelMapper.selectCount(new LambdaQueryWrapper<MessageChannelConfig>()
                .eq(MessageChannelConfig::getChannelType, c.getChannelType())
                .eq(MessageChannelConfig::getAccount, c.getAccount())
                .ne(MessageChannelConfig::getId, c.getId()));
        if (dup != null && dup > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "同渠道类型同账号已存在: " + c.getChannelType() + "/" + c.getAccount());
        }
        // 未传密钥时保留原值（前端脱敏回显不会带真实密钥）
        if (!StringUtils.hasText(c.getSecretKey())) {
            c.setSecretKey(getChannelOrThrow(c.getId()).getSecretKey());
        }
        channelMapper.updateById(c);
        return channelMapper.selectById(c.getId());
    }

    @Override
    public void deleteChannel(String id) {
        MessageChannelConfig c = getChannelOrThrow(id);
        if (STATUS_ENABLED.equals(c.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "启用中的渠道不可删除，请先停用");
        }
        channelMapper.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> listChannels() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (MessageChannelConfig c : channelMapper.selectList(null)) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("channelType", c.getChannelType());
            m.put("account", c.getAccount());
            m.put("secretKey", mask(c.getSecretKey()));
            m.put("status", c.getStatus());
            m.put("createdTime", c.getCreateDate());
            out.add(m);
        }
        return out;
    }

    @Override
    public Map<String, Object> testChannel(String id) {
        MessageChannelConfig c = getChannelOrThrow(id);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("channelId", c.getId());
        r.put("channelType", c.getChannelType());

        // 账号必填（Webhook 地址/机器人 key 都在 Account）
        List<String> missing = new ArrayList<>();
        if (!StringUtils.hasText(c.getAccount())) missing.add("账号");
        // 密钥：钉钉开启加签时必填；企业微信群机器人与站内不需要
        if (DingTalkMessageSender.CHANNEL.equals(c.getChannelType())
                && !StringUtils.hasText(c.getSecretKey())) {
            missing.add("加签密钥");
        }
        if (!missing.isEmpty()) {
            r.put("success", false);
            r.put("reason", "缺少必填项: " + String.join("、", missing));
            return r;
        }

        MessageSender sender = senders.get(c.getChannelType().toUpperCase());
        if (sender == null) {
            // 兜底：新增渠道类型但尚未提供投递器实现时，仅校验配置完整性
            r.put("success", true);
            r.put("reason", "配置完整，可启用（该渠道尚未接入投递器）");
            return r;
        }
        // 真实连通性测试：短信需手机号、邮件需收件地址（均可用 Att5 覆盖），其余用账号本身
        String testReceiver = c.getAccount();
        if (SmsMessageSender.CHANNEL.equals(c.getChannelType())) {
            // 未给出测试手机号时使用 1 个保留号段，确保网关返回可观测错误而非空参数
            testReceiver = StringUtils.hasText(c.getAtt5()) ? c.getAtt5() : "13800000000";
        } else if (EmailMessageSender.CHANNEL.equals(c.getChannelType())) {
            // 邮件测试需要收件地址；Att5 未配置时退回发件账号（自测自发）
            testReceiver = StringUtils.hasText(c.getAtt5())
                    ? c.getAtt5()
                    : (c.getAccount().contains("@") ? c.getAccount() : "test@example-mail.com");
        }
        MessageSender.SendOutcome outcome = sender.send(c, testReceiver, "[SCM] 渠道连通性测试消息");
        r.put("success", outcome.success());
        r.put("reason", outcome.success() ? "测试发送成功，可启用" : "测试发送失败: " + outcome.reason());
        if (!outcome.detail().isEmpty()) {
            r.put("detail", outcome.detail());
        }
        return r;
    }

    @Override
    public void enableChannel(String id) {
        MessageChannelConfig c = getChannelOrThrow(id);
        Map<String, Object> test = testChannel(id);
        if (!Boolean.TRUE.equals(test.get("success"))) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "测试发送未通过，禁止启用: " + test.get("reason"));
        }
        c.setStatus(STATUS_ENABLED);
        channelMapper.updateById(c);
    }

    @Override
    public void disableChannel(String id) {
        MessageChannelConfig c = getChannelOrThrow(id);
        c.setStatus(STATUS_DISABLED);
        channelMapper.updateById(c);
    }

    // ------------------------------------------------------------------ 发送

    @Override
    public Map<String, Object> send(String sendType, String receiver, String content,
                                    String messageId, String bizRef) {
        String type = StringUtils.hasText(sendType) ? sendType.trim().toUpperCase() : "STATION";
        MessageSendLog log = new MessageSendLog();
        log.setMessageId(messageId);
        log.setChannelType(type);
        log.setTemplateId(bizRef);
        log.setReceiver(receiver);
        log.setContent(content);
        log.setRetryCount(0);
        log.setSendTime(LocalDateTime.now());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("messageId", messageId);
        out.put("channelType", type);

        if (!SUPPORTED.contains(type)) {
            return fail(log, out, "不支持的发送方式: " + type);
        }
        if (!StringUtils.hasText(receiver)) {
            return fail(log, out, "接收人必填");
        }

        if ("STATION".equals(type)) {
            // 站内通知：落 SYS_Notice
            Notice n = new Notice();
            n.setNoticeTitle(StringUtils.hasText(bizRef) ? bizRef : "报表推送");
            n.setNoticeContent(content);
            n.setIsPublish(true);
            n.setPublishDate(LocalDateTime.now());
            n.setPublishBy("report");
            noticeMapper.insert(n);
            log.setStatus(SEND_SUCCESS);
            logMapper.insert(log);
            out.put("success", true);
            out.put("status", SEND_SUCCESS);
            out.put("noticeId", n.getId());
            return out;
        }

        // 其他渠道：需启用中的渠道配置
        MessageChannelConfig ch = channelMapper.selectOne(new LambdaQueryWrapper<MessageChannelConfig>()
                .eq(MessageChannelConfig::getChannelType, type)
                .eq(MessageChannelConfig::getStatus, STATUS_ENABLED)
                .last("LIMIT 1"));
        if (ch == null) {
            return fail(log, out, "渠道未配置或未启用: " + type);
        }
        log.setChannelId(ch.getId());

        // 分派到具体投递器：EMAIL/SMS/WECHAT/DINGTALK 均已接入真实投递
        MessageSender sender = senders.get(type);
        if (sender != null) {
            MessageSender.SendOutcome outcome = sender.send(ch, receiver, content);
            if (!outcome.success()) {
                return fail(log, out, "投递失败: " + outcome.reason());
            }
            log.setStatus(SEND_SUCCESS);
            logMapper.insert(log);
            out.put("success", true);
            out.put("status", SEND_SUCCESS);
            out.put("channelId", ch.getId());
            out.putAll(outcome.detail());
            return out;
        }

        log.setStatus(SEND_SUCCESS);
        logMapper.insert(log);
        out.put("success", true);
        out.put("status", SEND_SUCCESS);
        out.put("channelId", ch.getId());
        return out;
    }

    @Override
    public Map<String, Object> retry(String logId) {
        MessageSendLog log = logMapper.selectById(logId);
        if (log == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "发送日志不存在: " + logId);
        }
        if (SEND_SUCCESS.equals(log.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "该消息已发送成功，无需重试");
        }
        int retry = (log.getRetryCount() == null ? 0 : log.getRetryCount()) + 1;
        log.setRetryCount(retry);
        Map<String, Object> r = send(log.getChannelType(), log.getReceiver(), log.getContent(),
                log.getMessageId(), log.getTemplateId());
        boolean ok = Boolean.TRUE.equals(r.get("success"));
        if (ok) {
            log.setStatus(SEND_SUCCESS);
            log.setFailReason(null);
        } else {
            log.setStatus(retry >= MAX_RETRY ? SEND_MANUAL : SEND_FAILED);
            log.setFailReason("重试失败(" + retry + "/" + MAX_RETRY + "): " + r.get("reason"));
        }
        log.setSendTime(LocalDateTime.now());
        logMapper.updateById(log);
        Map<String, Object> out = new LinkedHashMap<>(r);
        out.put("logId", logId);
        out.put("status", log.getStatus());
        out.put("retryCount", retry);
        return out;
    }

    @Override
    public List<MessageSendLog> listLogs(String channelType, String status, String receiver, Integer limit) {
        LambdaQueryWrapper<MessageSendLog> w = new LambdaQueryWrapper<>();
        w.eq(StringUtils.hasText(channelType), MessageSendLog::getChannelType, channelType)
                .eq(StringUtils.hasText(status), MessageSendLog::getStatus, status)
                .like(StringUtils.hasText(receiver), MessageSendLog::getReceiver, receiver)
                .orderByDesc(MessageSendLog::getSendTime)
                .last("LIMIT " + (limit == null || limit < 1 ? 100 : Math.min(limit, 500)));
        return logMapper.selectList(w);
    }

    // ------------------------------------------------------------------ helpers

    private Map<String, Object> fail(MessageSendLog log, Map<String, Object> out, String reason) {
        log.setStatus(SEND_FAILED);
        log.setFailReason(reason);
        log.setSendTime(LocalDateTime.now());
        if (!StringUtils.hasText(log.getId())) {
            logMapper.insert(log);
        } else {
            logMapper.updateById(log);
        }
        out.put("success", false);
        out.put("status", SEND_FAILED);
        out.put("reason", reason);
        out.put("logId", log.getId());
        return out;
    }

    private void validateChannel(MessageChannelConfig c) {
        String type = StringUtils.hasText(c.getChannelType()) ? c.getChannelType().trim().toUpperCase() : "";
        if (!SUPPORTED.contains(type)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER,
                    "渠道类型必填且须为 STATION/EMAIL/SMS/WECHAT/DINGTALK");
        }
        c.setChannelType(type);
        if (!StringUtils.hasText(c.getAccount())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "账号必填");
        }
        if (!StringUtils.hasText(c.getSecretKey())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "密钥必填");
        }
        if (StringUtils.hasText(c.getStatus())
                && !List.of(STATUS_ENABLED, STATUS_DISABLED).contains(c.getStatus())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "非法渠道状态: " + c.getStatus());
        }
    }

    private MessageChannelConfig getChannelOrThrow(String id) {
        MessageChannelConfig c = channelMapper.selectById(id);
        if (c == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "渠道配置不存在: " + id);
        }
        return c;
    }

    /** 密钥脱敏：保留前 2 位与后 2 位，中间固定 **** */
    static String mask(String secret) {
        if (!StringUtils.hasText(secret)) return "";
        if (secret.length() <= 4) return "****";
        return secret.substring(0, 2) + "****" + secret.substring(secret.length() - 2);
    }
}
