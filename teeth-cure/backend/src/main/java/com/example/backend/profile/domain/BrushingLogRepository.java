package com.example.backend.profile.domain;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BrushingLogRepository extends JpaRepository<BrushingLog, Long> {

    List<BrushingLog> findByProfile_profileIdOrderByCreatedAtDesc(Long profileId);

    List<BrushingLog> findByProfile_profileIdAndCreatedAtBetweenOrderByCreatedAtAsc(
            Long profileId,
            LocalDateTime startInclusive,
            LocalDateTime endExclusive
    );
}

