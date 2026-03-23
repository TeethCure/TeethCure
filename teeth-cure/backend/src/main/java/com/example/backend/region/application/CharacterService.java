package com.example.backend.region.application;

import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.ProfileExceptionCode;
import com.example.backend.profile.domain.Profile;
import com.example.backend.profile.domain.ProfileCharacter;
import com.example.backend.profile.domain.ProfileCharacterRepository;
import com.example.backend.profile.domain.ProfileRepository;
import com.example.backend.region.domain.Character;
import com.example.backend.region.domain.CharacterRepository;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterCollectionListResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterDetailResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.OwnedCharacterItem;
import com.example.backend.region.presentation.dto.CharacterDtos.UnlockableCharacterResponse;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CharacterService {

    private final ProfileRepository profileRepository;
    private final ProfileCharacterRepository profileCharacterRepository;
    private final CharacterRepository characterRepository;

    /**
     * 해당 프로필이 보유한 캐릭터 목록
     */
    @Transactional(readOnly = true)
    public CharacterCollectionListResponse getProfileCharacters(Long profileId) {
        profileRepository.getByProfileId(profileId);

        List<ProfileCharacter> profileList = profileCharacterRepository.findByProfile_profileId(
                profileId);
        List<OwnedCharacterItem> items = profileList.stream()
                .map(pc -> {
                    Character c = pc.getCharacter();
                    return new OwnedCharacterItem(
                            c.getCharacterId(),
                            c.getCharacterName(),
                            c.getCharacterMainImageUrl()
                    );
                })
                .toList();
        return new CharacterCollectionListResponse(items);
    }

    /**
     * 캐릭터 상세 조회
     */
    @Transactional(readOnly = true)
    public CharacterDetailResponse getCharacterInfo(Long profileId, int characterId) {
        profileRepository.getByProfileId(profileId);

        ProfileCharacter pc =
                profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profileId, characterId);

        if (pc == null) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_NOT_FOUND);
        }

        Character character = characterRepository.getByCharacterId(characterId);
        return new CharacterDetailResponse(
                pc.getProfileCharacterId(),
                pc.isSelected(),
                character.getCharacterId(),
                character.getCharacterName(),
                character.getRegion().getRegionName(),
                character.getCharacterStoryVideoUrl(),
                character.getCharacterMainImageUrl(),
                character.getCharacterDescription()
        );
    }

    /**
     * 메인 캐릭터 등록
     */
    @Transactional
    public void changeMainCharacter(Long profileId, int characterId) {
        profileRepository.getByProfileId(profileId);

        ProfileCharacter pc =
                profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profileId, characterId);
        if (pc == null) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_NOT_FOUND);
        }

        ProfileCharacter mainPc =
                profileCharacterRepository.findByProfile_profileIdAndIsSelectedTrue(profileId);
        if (mainPc != null && !mainPc.getProfileCharacterId().equals(pc.getProfileCharacterId())) {
            mainPc.setSelected(false);
        }
        pc.setSelected(true);
    }

    /**
     * 미보유 캐릭터 1개 랜덤 조회
     */
    @Transactional(readOnly = true)
    public Optional<UnlockableCharacterResponse> getUnlockableCharacter(Long profileId) {
        profileRepository.getByProfileId(profileId);

        List<ProfileCharacter> owned = profileCharacterRepository.findByProfile_profileId(
                profileId);
        Set<Integer> ownedIds = new HashSet<>();
        for (ProfileCharacter profileCharacter : owned) {
            ownedIds.add(profileCharacter.getCharacter().getCharacterId());
        }

        List<Character> allCharacters = characterRepository.findAll();

        List<Character> unlockable = allCharacters.stream()
                .filter(c -> !ownedIds.contains(c.getCharacterId()))
                .toList();

        if (unlockable.isEmpty()) {
            return Optional.empty();
        }

        int index = ThreadLocalRandom.current().nextInt(unlockable.size());
        Character chosen = unlockable.get(index);
        return Optional.of(new UnlockableCharacterResponse(
                chosen.getCharacterId(),
                chosen.getCharacterName(),
                chosen.getCharacterMainImageUrl()
        ));
    }

    /**
     * 기본 캐릭터 추가(프로필 생성 시 호출)
     */
    @Transactional
    public void unlockDefaultCharacter(Long profileId) {
        Profile profile = profileRepository.getByProfileId(profileId);
        Character character = characterRepository.getByIsDefaultTrue();

        ProfileCharacter newCharacter = new ProfileCharacter(profile, character);
        newCharacter.setSelected(true);
    }

    /**
     * 새 캐릭터 추가
     */
    @Transactional
    public void unlockNewCharacter(Long profileId, int characterId) {
        Profile profile = profileRepository.getByProfileId(profileId);

        ProfileCharacter existing =
                profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profileId, characterId);
        if (existing != null) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_ALREADY);
        }

        Character character = characterRepository.getByCharacterId(characterId);

        ProfileCharacter newCharacter = new ProfileCharacter(profile, character);
        profileCharacterRepository.save(newCharacter);
    }
}
