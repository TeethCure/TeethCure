package com.example.backend.profile.domain;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Integer> {

    List<Photo> findByProfile_profileIdOrderByCreatedAtDesc(Long profileId);

    List<Photo> findByProfile_profileIdAndBrushingLog_BrushingLogIdOrderByCreatedAtDesc(
            Long profileId,
            Long brushingLogId
    );

    // brushingLog.createdAt 범위로 Photo를 한 번의 join query로 조회
    @Query("""
            select p
            from Photo p
            join fetch p.brushingLog b
            join fetch p.profile pr
            where pr.profileId = :profileId
              and b.createdAt >= :startInclusive
              and b.createdAt < :endExclusive
            order by p.createdAt desc
            """)
    List<Photo> findByProfileIdAndBrushingLogCreatedAtRange(
            @Param("profileId") Long profileId,
            @Param("startInclusive") LocalDateTime startInclusive,
            @Param("endExclusive") LocalDateTime endExclusive
    );
}

