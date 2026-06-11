// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\service\GuestService.java
package com.example.aichat.service;

import com.example.aichat.entity.Visitor;
import com.example.aichat.repository.VisitorRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GuestService {

    private final VisitorRepository visitorRepository;
    private final int defaultMaxUses;

    public GuestService(
            VisitorRepository visitorRepository,
            @Value("${guest.max-uses:3}") int defaultMaxUses
    ) {
        this.visitorRepository = visitorRepository;
        this.defaultMaxUses = defaultMaxUses;
    }

    /** 查询剩余次数（不影响计数） */
    public int getRemainingUses(String visitorId) {
        Visitor visitor = visitorRepository.findByVisitorId(visitorId).orElse(null);
        if (visitor == null) {
            return defaultMaxUses;
        }
        return Math.max(0, visitor.getMaxUses() - visitor.getUses());
    }

    /** 尝试使用一次：还有剩余则 uses+1 并返回剩余；否则返回 -1 表示用完 */
    @Transactional
    public int consumeOne(String visitorId) {
        Visitor visitor = visitorRepository.findByVisitorId(visitorId).orElseGet(() -> {
            Visitor v = new Visitor();
            v.setVisitorId(visitorId);
            v.setUses(0);
            v.setMaxUses(defaultMaxUses);
            return v;
        });

        int remaining = visitor.getMaxUses() - visitor.getUses();
        if (remaining <= 0) {
            return -1; // 已用完
        }

        visitor.setUses(visitor.getUses() + 1);
        visitorRepository.save(visitor);
        return visitor.getMaxUses() - visitor.getUses();
    }

    /** 是否还有剩余次数可使用 */
    public boolean hasRemaining(String visitorId) {
        return getRemainingUses(visitorId) > 0;
    }
}