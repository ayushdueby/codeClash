package com.codeclash.controller;

import com.codeclash.dto.MatchDto;
import com.codeclash.dto.SubmissionDto;
import com.codeclash.dto.WsMessages.SubmitRequest;
import com.codeclash.repository.MatchRepository;
import com.codeclash.service.BattleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchRepository matchRepository;
    private final BattleService battleService;

    public MatchController(MatchRepository matchRepository, BattleService battleService) {
        this.matchRepository = matchRepository;
        this.battleService = battleService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchDto> getMatch(@PathVariable UUID id) {
        return matchRepository.findById(id)
                .map(m -> ResponseEntity.ok(MatchDto.from(m)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<SubmissionDto> submit(
            @PathVariable UUID id,
            @RequestBody SubmitRequest req,
            Principal principal) {
        SubmissionDto result = battleService.submit(id, principal.getName(), req.code());
        return ResponseEntity.ok(result);
    }
}
