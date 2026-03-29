package com.example.backend.profile.domain;

import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.ProfileExceptionCode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {

    List<Profile> findByAccount_Id(Long accountId);

    long countByAccount_Id(Long accountId);

    default Profile getByProfileId(Long profileId) {
        return findById(profileId).orElseThrow(
                () -> new GlobalException(ProfileExceptionCode.PROFILE_NOT_FOUND));
    }

    Optional<Profile> findByProfileId(Long profileId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Profile p
            set p.lastBrushingAt = :lastBrushingAt
            where p.profileId = :profileId
            """)
    void updateLastBrushingAt(
            @Param("profileId") Long profileId,
            @Param("lastBrushingAt") LocalDateTime lastBrushingAt
    );
}

