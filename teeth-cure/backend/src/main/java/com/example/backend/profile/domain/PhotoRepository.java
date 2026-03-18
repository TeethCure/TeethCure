package com.example.backend.profile.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Integer> {

    List<Photo> findByProfile_profileIdOrderByCreatedAtDesc(Long profileId);

    List<Photo> findByProfile_profileIdAndBrushingLog_BrushingLogIdOrderByCreatedAtDesc(
            Long profileId,
            Long brushingLogId
    );

    List<Photo> findByProfile_profileIdAndBrushingLogInOrderByCreatedAtDesc(
            Long profileId,
            List<BrushingLog> brushingLogs
    );
}

