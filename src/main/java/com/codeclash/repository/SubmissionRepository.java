package com.codeclash.repository;

import com.codeclash.domain.Match;
import com.codeclash.domain.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {
    List<Submission> findByMatch(Match match);
}
