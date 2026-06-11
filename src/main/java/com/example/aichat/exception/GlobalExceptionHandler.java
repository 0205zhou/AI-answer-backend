package com.example.aichat.exception;

import com.example.aichat.dto.MessageResponse;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<MessageResponse> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(e -> e.getDefaultMessage() == null ? "参数校验失败" : e.getDefaultMessage())
                .orElse("参数校验失败");
        return ResponseEntity.badRequest().body(new MessageResponse(msg));
    }

    @ExceptionHandler({IllegalArgumentException.class, JwtException.class})
    public ResponseEntity<MessageResponse> handleBadRequest(Exception ex) {
        return ResponseEntity.badRequest().body(new MessageResponse(ex.getMessage()));
    }

    /** 未登录 / 游客试用次数用完 → 返回 401 或 403 */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<MessageResponse> handleState(IllegalStateException ex) {
        String msg = ex.getMessage();
        if (msg != null && msg.contains("未登录")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse(msg));
        }
        if (msg != null && msg.contains("免费试用次数已用完")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse(msg));
        }
        return ResponseEntity.badRequest().body(new MessageResponse(msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleServer(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MessageResponse("服务异常：" + ex.getMessage()));
    }
}