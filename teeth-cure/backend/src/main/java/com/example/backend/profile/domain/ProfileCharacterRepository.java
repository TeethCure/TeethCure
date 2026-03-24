package com.example.backend.profile.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileCharacterRepository extends JpaRepository<ProfileCharacter, Long> {

    List<ProfileCharacter> findByProfile_profileId(Long profileId);

    long countByProfile_profileId(Long profileId);

    ProfileCharacter findByProfile_profileIdAndIsSelectedTrue(Long profileId);

    ProfileCharacter findByProfile_profileIdAndCharacter_characterId(Long profileId,
            Long characterId);
}

