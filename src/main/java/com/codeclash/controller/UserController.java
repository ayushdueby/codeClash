package com.codeclash.controller;

import com.codeclash.domain.User;
import com.codeclash.dto.MatchDto;
import com.codeclash.dto.UserDto;
import com.codeclash.repository.MatchRepository;
import com.codeclash.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final MatchRepository matchRepository;

    public UserController(UserRepository userRepository, MatchRepository matchRepository) {
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
    }

    @GetMapping("/{username}")
    public ResponseEntity<Map<String, Object>> profile(@PathVariable String username) {
        return userRepository.findByUsername(username)
                .map(user -> {
                    List<MatchDto> recentMatches = matchRepository
                            .findRecentByUser(user, PageRequest.of(0, 10))
                            .stream()
                            .map(MatchDto::from)
                            .toList();
                    return ResponseEntity.ok(Map.of(
                            "user", UserDto.from(user),
                            "recentMatches", recentMatches
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> me(java.security.Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .map(u -> ResponseEntity.ok(UserDto.from(u)))
                .orElse(ResponseEntity.notFound().build());
    }
}
