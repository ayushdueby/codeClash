package com.codeclash.controller;

import com.codeclash.service.MatchmakingService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
public class MatchmakingController {

    private final MatchmakingService matchmakingService;

    public MatchmakingController(MatchmakingService matchmakingService) {
        this.matchmakingService = matchmakingService;
    }

    @MessageMapping("/matchmaking/join")
    public void joinQueue(Principal principal) {
        matchmakingService.joinQueue(principal.getName());
    }

    @MessageMapping("/matchmaking/leave")
    public void leaveQueue(Principal principal) {
        matchmakingService.leaveQueue(principal.getName());
    }
}
