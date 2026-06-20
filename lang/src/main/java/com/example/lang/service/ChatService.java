package com.example.lang.service;

import com.example.lang.dto.ChatRequest;
import com.example.lang.entity.Conversation;
import com.example.lang.entity.ImageGallery;
import com.example.lang.entity.Message;
import com.example.lang.mapper.ConversationMapper;
import com.example.lang.mapper.ImageGalleryMapper;
import com.example.lang.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.*;

/**
 * 聊天服务。
 * <p>核心业务逻辑：处理消息发送（含意图识别、文生图、对话记忆）、
 * 会话管理、历史消息加载、自动标题生成。</p>
 */
@Service
public class ChatService {

    @Autowired
    private ConversationMapper conversationMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private ImageGalleryMapper imageGalleryMapper;

    @Autowired
    private ModelService modelService;

    @Autowired
    private ImageService imageService;

    /** 意图识别提示词 */
    private static final String INTENT_PROMPT =
            "请判断以下用户输入是否为绘画/画图/图片生成请求（即用户想生成一张图片）。" +
            "如果是，只返回数字1；如果不是，只返回数字0。不要返回其他任何内容。\n用户输入：";

    /** 标题生成提示词 */
    private static final String TITLE_PROMPT =
            "请用3-6个字概括以下对话的主题，直接返回标题，不要加引号和多余内容。\n用户说：";

    /** 获取会话列表时取最近多少条消息作为上下文 */
    private static final int MAX_HISTORY = 10;

    /**
     * 发送消息（核心方法）。
     * <p>1. 如果 conversationId 为空，创建新会话
     *    2. 保存用户消息到数据库
     *    3. 判断是否为绘图意图
     *    4. 调用对应服务（聊天 / 画图）
     *    5. 保存 AI 回复到数据库
     *    6. 如果是新会话的第一轮，自动生成标题</p>
     *
     * @param userId    当前用户 ID
     * @param request   聊天请求（消息内容 + 可选会话ID + 可选模型类型）
     * @return 包含回复内容、类型、会话信息的 Map
     */
    @Transactional
    public Map<String, Object> sendMessage(Long userId, ChatRequest request) {
        long start = System.currentTimeMillis();
        String userMessage = request.getMessage();
        String modelType = request.getModelType();

        // 1. 获取或创建会话
        Conversation conv = getOrCreateConversation(userId, request.getConversationId(), modelType);
        Long convId = conv.getId();

        // 判断是否是第一轮（用于后续生成标题）
        Long msgCount = messageMapper.selectCount(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getConversationId, convId));

        // 2. 保存用户消息
        Message userMsg = new Message();
        userMsg.setConversationId(convId);
        userMsg.setRole("user");
        userMsg.setContent(userMessage);
        userMsg.setMessageType("text");
        messageMapper.insert(userMsg);

        // 3. 意图识别
        String replyContent;
        String replyType;
        String imageUrl = null;

        try {
            String intent = modelService.chat(INTENT_PROMPT + userMessage, modelType);
            boolean isDraw = intent != null && intent.trim().equals("1");

            if (isDraw) {
                // 4a. 绘图请求
                replyType = "image";
                imageUrl = imageService.generateImage(userMessage);
                replyContent = imageUrl != null ? imageUrl : "图片生成失败，请稍后重试。";
            } else {
                // 4b. 普通聊天（带历史记忆）
                replyType = "text";
                replyContent = chatWithHistory(convId, userMessage, modelType);
            }
        } catch (Exception e) {
            e.printStackTrace();
            replyContent = "请求失败: " + e.getMessage();
            replyType = "text";
        }

        // 5. 保存 AI 回复
        long duration = System.currentTimeMillis() - start;
        Message aiMsg = new Message();
        aiMsg.setConversationId(convId);
        aiMsg.setRole("assistant");
        aiMsg.setContent(replyContent);
        aiMsg.setMessageType(replyType);
        aiMsg.setImageUrl(imageUrl);
        aiMsg.setDurationMs((int) duration);
        messageMapper.insert(aiMsg);

        // 如果生成的是图片，同时保存到画廊
        if (imageUrl != null && isImageUrl(replyContent)) {
            ImageGallery gallery = new ImageGallery();
            gallery.setUserId(userId);
            gallery.setPrompt(userMessage);
            gallery.setImageUrl(imageUrl);
            gallery.setModelUsed("wanx-v1");
            gallery.setConversationId(convId);
            imageGalleryMapper.insert(gallery);
        }

        // 6. 如果是第一轮对话，自动生成标题
        if (msgCount == 0) {
            generateAndUpdateTitle(convId, userMessage, modelType);
        }

        // 构建响应
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("type", replyType);
        result.put("message", replyContent);
        result.put("conversationId", convId);
        result.put("title", conv.getTitle());
        result.put("duration", duration + "ms");
        return result;
    }

    // ========== 会话管理 ==========

    /** 获取用户的会话列表 */
    public List<Conversation> listConversations(Long userId) {
        return conversationMapper.selectByUserId(userId);
    }

    /** 获取会话的完整消息列表 */
    public List<Message> getConversationMessages(Long convId, Long userId) {
        // 先验证该会话属于当前用户
        Conversation conv = conversationMapper.selectById(convId);
        if (conv == null || !conv.getUserId().equals(userId)) {
            return Collections.emptyList();
        }
        return messageMapper.selectByConversationId(convId);
    }

    /** 删除会话 */
    @Transactional
    public boolean deleteConversation(Long convId, Long userId) {
        Conversation conv = conversationMapper.selectById(convId);
        if (conv == null || !conv.getUserId().equals(userId)) {
            return false;
        }
        // 外键级联删除，先删消息再删会话
        messageMapper.delete(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getConversationId, convId));
        conversationMapper.deleteById(convId);
        return true;
    }

    // ========== 私有方法 ==========

    /** 获取或创建会话 */
    private Conversation getOrCreateConversation(Long userId, Long conversationId, String modelType) {
        if (conversationId != null) {
            Conversation conv = conversationMapper.selectById(conversationId);
            if (conv != null && conv.getUserId().equals(userId)) {
                return conv;
            }
        }
        // 创建新会话
        Conversation conv = new Conversation();
        conv.setUserId(userId);
        conv.setTitle("新对话");
        conv.setModelType(modelType != null ? modelType : "ollama");
        conversationMapper.insert(conv);
        return conv;
    }

    /** 带历史记忆的聊天——从 DB 加载最近消息构建上下文 */
    private String chatWithHistory(Long convId, String userMessage, String modelType) throws Exception {
        // 从 DB 加载最近 MAX_HISTORY 条消息
        List<Message> recent = messageMapper.selectRecentByConversationId(convId, MAX_HISTORY);

        // 构建带上下文的提示词
        StringBuilder contextPrompt = new StringBuilder();
        contextPrompt.append("以下是我们的对话历史，请基于上下文回复用户最新的问题。\n\n");

        // recent 是按时间降序排列的，需要反转成升序
        Collections.reverse(recent);
        for (Message msg : recent) {
            String role = "user".equals(msg.getRole()) ? "用户" : "AI";
            contextPrompt.append(role).append("：").append(msg.getContent()).append("\n");
        }

        contextPrompt.append("\n用户：").append(userMessage).append("\nAI：");

        // 调用模型
        return modelService.chat(contextPrompt.toString(), modelType);
    }

    /** 自动生成会话标题 */
    private void generateAndUpdateTitle(Long convId, String userMessage, String modelType) {
        try {
            String title = modelService.chat(TITLE_PROMPT + userMessage, modelType);
            if (title != null && !title.isBlank()) {
                // 清理：去掉可能的引号和多余空格
                title = title.replaceAll("[\"\'“”]", "").trim();
                if (title.length() > 50) {
                    title = title.substring(0, 50);
                }
                Conversation conv = new Conversation();
                conv.setId(convId);
                conv.setTitle(title);
                conversationMapper.updateById(conv);
            }
        } catch (Exception e) {
            // 标题生成失败不影响主流程，静默处理
            System.err.println("标题生成失败: " + e.getMessage());
        }
    }

    /** 判断字符串是否为图片 URL */
    private boolean isImageUrl(String content) {
        return content != null && (content.startsWith("http://") || content.startsWith("https://"))
                && (content.contains(".jpg") || content.contains(".png")
                || content.contains(".jpeg") || content.contains(".webp")
                || content.contains("dashscope") || content.contains("aliyuncs"));
    }
}
