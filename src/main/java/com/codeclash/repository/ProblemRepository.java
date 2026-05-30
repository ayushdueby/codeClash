package com.codeclash.repository;

import com.codeclash.domain.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProblemRepository extends JpaRepository<Problem, UUID> {}
