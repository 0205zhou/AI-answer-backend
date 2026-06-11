package com.example.aichat.controller;

import com.example.aichat.dto.*;
import com.example.aichat.entity.Conversation;
import com.example.aichat.service.BailianService;
import com.example.aichat.service.ConversationService;
import com.example.aichat.service.GuestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController {

    private static final String SESSION_KEY = "loggedInUsername";

    private final BailianService bailianService;
    private final GuestService guestService;
    private final ConversationService conversationService;

    public ChatController(
            BailianService bailianService,
            GuestService guestService,
            ConversationService conversationService
    ) {
        this.bailianService = bailianService;
        this.guestService = guestService;
        this.conversationService = conversationService;
    }

    // ================== 登录用户聊天 ==================

    @PostMapping("/chat")
    public ChatResponse chat(
            @Valid @RequestBody ChatRequest request,
            HttpServletRequest httpRequest
    ) {
        // 从 Session 中取已登录用户名
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new IllegalStateException("未登录");
        }
        String username = (String) session.getAttribute(SESSION_KEY);
        if (username == null) {
            throw new IllegalStateException("未登录");
        }

        // 创建或选择会话
        Long convId = request.getConversationId();
        if (convId != null) {
            if (!conversationService.isOwner(convId, username, null)) {
                throw new IllegalArgumentException("无权访问该会话");
            }
        } else {
            Conversation newConv = conversationService.create(username, null,
                    "新对话 " + request.getMessage().substring(0, Math.min(20, request.getMessage().length())));
            convId = newConv.getId();
        }

        // 关键点：先拿该会话之前的历史（不包含本次消息），作为 AI 的上下文
        List<com.example.aichat.entity.Message> historyMessages =
                conversationService.getMessagesByConversationId(convId);

        // 写入用户消息
        conversationService.appendMessage(convId, "user", request.getMessage());

        // 调用 AI —— 传入历史上下文 + 当前用户名
        String answer = bailianService.chat(request.getMessage(), historyMessages, username);

        // 写入 AI 回复
        conversationService.appendMessage(convId, "assistant", answer);

        return new ChatResponse(answer);
    }

    // ================== 游客聊天（3次试用） ==================

    @PostMapping("/guest/chat")
    public GuestChatResponse guestChat(@Valid @RequestBody GuestChatRequest request) {
        String visitorId = request.getVisitorId();

        // 检查并扣减次数
        if (!guestService.hasRemaining(visitorId)) {
            throw new IllegalStateException("免费试用次数已用完，请登录后继续使用");
        }
        int remaining = guestService.consumeOne(visitorId);
        if (remaining < 0) {
            throw new IllegalStateException("免费试用次数已用完，请登录后继续使用");
        }

        // 创建或选择会话
        Long convId = request.getConversationId();
        if (convId != null) {
            if (!conversationService.isOwner(convId, null, visitorId)) {
                throw new IllegalArgumentException("无权访问该会话");
            }
        } else {
            Conversation newConv = conversationService.create(null, visitorId,
                    "新对话 " + request.getMessage().substring(0, Math.min(20, request.getMessage().length())));
            convId = newConv.getId();
        }

        // 关键点：先拿该会话之前的历史（不包含本次消息），作为 AI 的上下文
        List<com.example.aichat.entity.Message> historyMessages =
                conversationService.getMessagesByConversationId(convId);

        // 写入用户消息
        conversationService.appendMessage(convId, "user", request.getMessage());

        // 调用 AI —— 传入历史上下文
        String answer = bailianService.chat(request.getMessage(), historyMessages, null);

        // 写入 AI 回复
        conversationService.appendMessage(convId, "assistant", answer);

        return new GuestChatResponse(answer, remaining, convId);
    }

    @GetMapping("/guest/remaining")
    public GuestRemainingResponse getRemaining(@RequestParam("visitorId") String visitorId) {
        return new GuestRemainingResponse(guestService.getRemainingUses(visitorId));
    }

    // ================== 对话历史：登录用户 ==================

    @GetMapping("/conversations")
    public List<ConversationDTO> listConversations(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new IllegalStateException("未登录");
        }
        String username = (String) session.getAttribute(SESSION_KEY);
        if (username == null) {
            throw new IllegalStateException("未登录");
        }
        return conversationService.listByUsername(username);
    }

    @GetMapping("/conversations/{id}")
    public ConversationDetailResponse getConversation(
            @PathVariable("id") Long id,
            HttpServletRequest httpRequest
    ) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new IllegalStateException("未登录");
        }
        String username = (String) session.getAttribute(SESSION_KEY);
        if (username == null) {
            throw new IllegalStateException("未登录");
        }
        if (!conversationService.isOwner(id, username, null)) {
            throw new IllegalArgumentException("无权访问该会话");
        }
        return conversationService.getDetail(id)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在"));
    }

    @DeleteMapping("/conversations/{id}")
    public MessageResponse deleteConversation(
            @PathVariable("id") Long id,
            HttpServletRequest httpRequest
    ) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new IllegalStateException("未登录");
        }
        String username = (String) session.getAttribute(SESSION_KEY);
        if (username == null) {
            throw new IllegalStateException("未登录");
        }
        if (!conversationService.isOwner(id, username, null)) {
            throw new IllegalArgumentException("无权访问该会话");
        }
        conversationService.delete(id);
        return new MessageResponse("删除成功");
    }

    // ================== 对话历史：游客 ==================

    @GetMapping("/guest/conversations")
    public List<ConversationDTO> listGuestConversations(@RequestParam("visitorId") String visitorId) {
        return conversationService.listByVisitorId(visitorId);
    }

    @GetMapping("/guest/conversations/{id}")
    public ConversationDetailResponse getGuestConversation(
            @PathVariable("id") Long id,
            @RequestParam("visitorId") String visitorId
    ) {
        if (!conversationService.isOwner(id, null, visitorId)) {
            throw new IllegalArgumentException("无权访问该会话");
        }
        return conversationService.getDetail(id)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在"));
    }

    @DeleteMapping("/guest/conversations/{id}")
    public MessageResponse deleteGuestConversation(
            @PathVariable("id") Long id,
            @RequestParam("visitorId") String visitorId
    ) {
        if (!conversationService.isOwner(id, null, visitorId)) {
            throw new IllegalArgumentException("无权访问该会话");
        }
        conversationService.delete(id);
        return new MessageResponse("删除成功");
    }
}