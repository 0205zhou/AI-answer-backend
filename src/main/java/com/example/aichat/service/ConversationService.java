// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\service\ConversationService.java
package com.example.aichat.service;

import com.example.aichat.dto.ConversationDTO;
import com.example.aichat.dto.ConversationDetailResponse;
import com.example.aichat.dto.MessageDTO;
import com.example.aichat.entity.Conversation;
import com.example.aichat.entity.Message;
import com.example.aichat.repository.ConversationRepository;
import com.example.aichat.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public ConversationService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository
    ) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    /** 新建一个会话 */
    @Transactional
    public Conversation create(String username, String visitorId, String title) {
        Conversation c = new Conversation();
        c.setUsername(username);
        c.setVisitorId(visitorId);
        c.setTitle(title.length() > 200 ? title.substring(0, 200) : title);
        return conversationRepository.save(c);
    }

    /** 追加一条消息到会话 */
    @Transactional
    public void appendMessage(Long conversationId, String role, String content) {
        Optional<Conversation> optConv = conversationRepository.findById(conversationId);
        if (optConv.isEmpty()) {
            return;
        }
        Conversation conv = optConv.get();

        Message msg = new Message();
        msg.setConversationId(conversationId);
        msg.setRole(role);
        msg.setContent(content);
        messageRepository.save(msg);

        // 如果是第一条用户消息且标题是默认值，更新为用户输入的摘要
        if ("user".equals(role) && conv.getTitle().startsWith("新对话")) {
            conv.setTitle(content.length() > 200 ? content.substring(0, 200) : content);
        }
        conversationRepository.save(conv);
    }

    /** 登录用户：列出所有会话 */
    public List<ConversationDTO> listByUsername(String username) {
        return conversationRepository.findByUsernameOrderByUpdatedAtDesc(username)
                .stream()
                .map(ConversationDTO::new)
                .collect(Collectors.toList());
    }

    /** 游客：列出所有会话 */
    public List<ConversationDTO> listByVisitorId(String visitorId) {
        return conversationRepository.findByVisitorIdOrderByUpdatedAtDesc(visitorId)
                .stream()
                .map(ConversationDTO::new)
                .collect(Collectors.toList());
    }

    /** 获取单个会话详情（含消息） */
    public Optional<ConversationDetailResponse> getDetail(Long conversationId) {
        return conversationRepository.findById(conversationId).map(conv -> {
            List<MessageDTO> msgs = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)
                    .stream()
                    .map(MessageDTO::new)
                    .collect(Collectors.toList());
            return new ConversationDetailResponse(conv.getId(), conv.getTitle(), msgs);
        });
    }

    /** 校验会话归属（防止越权） */
    public boolean isOwner(Long conversationId, String username, String visitorId) {
        Optional<Conversation> optConv = conversationRepository.findById(conversationId);
        if (optConv.isEmpty()) {
            return false;
        }
        Conversation c = optConv.get();
        if (username != null) {
            return username.equals(c.getUsername());
        }
        if (visitorId != null) {
            return visitorId.equals(c.getVisitorId());
        }
        return false;
    }

    /** 获取该会话的全部历史消息（按时间正序） —— 供 AI 调用时做上下文使用 */
    public List<Message> getMessagesByConversationId(Long conversationId) {
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    /** 删除会话 */
    @Transactional
    public void delete(Long conversationId) {
        messageRepository.deleteByConversationId(conversationId);
        conversationRepository.deleteById(conversationId);
    }
}