package com.analyzer.airesume.repository;

import com.analyzer.airesume.entity.Analysis;
import com.analyzer.airesume.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnalysisRepository extends JpaRepository<Analysis, Long> {
    Optional<Analysis> findByResumeId(Long resumeId);
    Page<Analysis> findByResumeUser(User user, Pageable pageable);
}
