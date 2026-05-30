package com.codeclash.controller;

import com.codeclash.dto.UserDto;
import com.codeclash.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final UserRepository userRepository;

    public LeaderboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<UserDto> leaderboard(@RequestParam(defaultValue = "50") int limit) {
        int cap = Math.min(limit, 100);
        return userRepository.findAllByOrderByEloDesc(PageRequest.of(0, cap))
                .stream()
                .map(UserDto::from)
                .toList();
    }
}
