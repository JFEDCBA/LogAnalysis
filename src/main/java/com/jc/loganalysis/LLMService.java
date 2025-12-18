package com.jc.loganalysis;

import ai.z.openapi.ZhipuAiClient;
import ai.z.openapi.service.model.*;
import java.util.ArrayList;
import java.util.List;

public class LLMService {

    // 你的 API Key (请注意妥善保管，不要上传到公开仓库)
    private static final String API_KEY = "b0f534baab2f457485f96fd365467fa6.8zqGO4lA3ySSmlje";

    private final ZhipuAiClient client;

    public LLMService() {
        this.client = ZhipuAiClient.builder()
                .apiKey(API_KEY)
                .build();
    }

    /**
     * 核心方法：发送日志并获取诊断
     * @param errorLog 异常日志文本
     * @return AI 的分析结果 (HTML 格式)
     */
    public String diagnose(String errorLog) {
        List<ChatMessage> messages = new ArrayList<>();

        // 🔴【关键修改】System Role: 强制要求返回 HTML 格式，而不是 Markdown
        // 在 LLMService.java 中

        // 在 LLMService.java 中修改 Prompt
        // 在 LLMService.java 中

        String systemPrompt = "你是一位资深的 Java 架构师。请深入分析用户提供的异常日志。" +
                "【输出格式规范】" +
                "1. 必须且只能返回 HTML 的 <body> 内部标签。" +
                "2. 【严禁】使用 markdown 标记（如 ```html），直接写原生 HTML。" +
                "3. 【严禁】使用 Emoji 表情，请用纯文本符号替代。" +
                "4. 【严禁】包含 <head> 或 <body> 标签，只返回内容片段。" +
                "5. 【严禁】在结尾添加任何“元数据”或“自我解释”（例如：‘我已遵循指示’、‘没有使用 Emoji’等），违者扣分。" +
                "【内容结构要求】" +
                "1. 第一部分使用 <h3> 错误核心</h3>：用一句话概括错误类型。" +
                "2. 第二部分使用 <h3> 原因分析</h3>：详细解释为什么会报错（例如：模块化限制、空指针、依赖缺失等）。" +
                "3. 第三部分使用 <h3> 解决方案</h3>：给出具体的修复步骤。" +
                "4. 第四部分使用 <h3> 修复代码</h3>：如果涉及代码修改，请用 <pre><code> 包裹代码块。" +
                "5. 重点关键词请使用 <b> 或 <span style='color:#e74c3c;'> 标红。";

        messages.add(ChatMessage.builder()
                .role(ChatMessageRole.SYSTEM.value())
                .content(systemPrompt)
                .build());

        // User Role: 放入用户的日志
        messages.add(ChatMessage.builder()
                .role(ChatMessageRole.USER.value())
                .content("请分析以下日志：\n" + errorLog)
                .build());

        // 创建请求
        ChatCompletionCreateParams request = ChatCompletionCreateParams.builder()
                .model("glm-4")
                .messages(messages)
                .build();

        try {
            // 发送请求
            ChatCompletionResponse response = client.chat().createChatCompletion(request);

            // 解析结果
            if (response.isSuccess()
                    && response.getData() != null
                    && response.getData().getChoices() != null
                    && !response.getData().getChoices().isEmpty()) {

                return response.getData().getChoices().get(0).getMessage().getContent().toString();
            } else {
                return "<h3>⚠️ 诊断失败</h3><p>API 返回错误: " + response.getMsg() + "</p>";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "<h3>❌ 系统错误</h3><p>" + e.getMessage() + "</p>";
        }
    }
}