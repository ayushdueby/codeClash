package com.codeclash.repository;

import com.codeclash.domain.Match;
import com.codeclash.domain.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface MatchRepository extends JpaRepository<Match, UUID> {

    @Query("SELECT m FROM Match m WHERE (m.playerWhite = :user OR m.playerBlack = :user) AND m.status = 'COMPLETE' ORDER BY m.endedAt DESC")
    List<Match> findRecentByUser(@Param("user") User user, Pageable pageable);
}
