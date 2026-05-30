package com.codeclash.websocket;

import com.codeclash.service.BattleService;
import com.codeclash.service.MatchmakingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;

@Component
public class SessionDisconnectListener {

    private static final Logger log = LoggerFactory.getLogger(SessionDisconnectListener.class);

    private final MatchmakingService matchmakingService;
    private final BattleService battleService;

    public SessionDisconnectListener(MatchmakingService matchmakingService, BattleService battleService) {
        this.matchmakingService = matchmakingService;
        this.battleService = battleService;
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        Principal principal = event.getUser();
        if (principal == null) return;

        String username = principal.getName();
        log.info("WebSocket disconnect for user: {}", username);

        matchmakingService.leaveQueue(username);
        battleService.handleDisconnect(username);
    }
}
