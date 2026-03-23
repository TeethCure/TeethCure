package com.example.backend.profile.domain;

import com.example.backend.region.domain.Character;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileCharacterRepository extends JpaRepository<ProfileCharacter, Long> {

    /**
     * 프로필이 보유한 캐릭터의 id, 이름, 메인 이미지 URL — {@code profile_characters}와 {@code characters} join 1회
     */
    @Query("""
            select c.characterId as characterId,
                   c.characterName as characterName,
                   c.characterMainImageUrl as characterMainImageUrl
            from ProfileCharacter pc
            join pc.character c
            where pc.profile.profileId = :profileId
            order by c.characterId asc
            """)
    List<Character> findListItemByProfileId(
            @Param("profileId") Long profileId
    );

    List<ProfileCharacter> findByProfile_profileId(Long profileId);

    ProfileCharacter findByProfile_profileIdAndIsSelectedTrue(Long profileId);

    ProfileCharacter findByProfile_profileIdAndCharacter_characterId(Long profileId,
            Long characterId);

    List<ProfileCharacter> findByProfile_profileIdAndCharacter_Region_RegionId(
            Long profileId,
            Long regionId
    );
}

