package com.example.backend.profile.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileCharacterRepository extends JpaRepository<ProfileCharacter, Long> {

    List<ProfileCharacter> findByProfile_profileId(Long profileId);

    long countByProfile_profileId(Long profileId);

    ProfileCharacter findByProfile_profileIdAndIsSelectedTrue(Long profileId);

    boolean existsByProfile_profileIdAndCharacter_characterId(Long profileId, int characterId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ProfileCharacter pc
            set pc.isSelected = false
            where pc.profile.profileId = :profileId
            """)
    void clearSelectedByProfileId(@Param("profileId") Long profileId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ProfileCharacter pc
            set pc.isSelected = true
            where pc.profile.profileId = :profileId
              and pc.character.characterId = :characterId
            """)
    int selectMainCharacter(
            @Param("profileId") Long profileId,
            @Param("characterId") int characterId
    );
}

