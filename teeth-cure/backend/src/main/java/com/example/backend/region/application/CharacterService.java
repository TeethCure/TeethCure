package com.example.backend.region.application;

import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.ProfileExceptionCode;
import com.example.backend.profile.domain.Profile;
import com.example.backend.profile.domain.ProfileCharacter;
import com.example.backend.profile.domain.ProfileCharacterRepository;
import com.example.backend.profile.domain.ProfileRepository;
import com.example.backend.region.domain.Character;
import com.example.backend.region.domain.CharacterRepository;
import com.example.backend.region.domain.RegionRepository;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterCatalogItem;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterCollectionListResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterDetailResponse;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CharacterService {

    private final ProfileRepository profileRepository;
    private final ProfileCharacterRepository profileCharacterRepository;
    private final CharacterRepository characterRepository;
    private final RegionRepository regionRepository;

    @Value("${video.video-path}")
    private String videoLocalPath;

    /**
     * 도감 조회: 프로필이 보유한 캐릭터 목록 조회
     */
    @Transactional(readOnly = true)
    public CharacterCollectionListResponse getProfileCharacters(Long profileId) {
        profileRepository.getByProfileId(profileId);

        List<Character> rows =
                profileCharacterRepository.findListItemByProfileId(profileId);
        List<CharacterCatalogItem> items = rows.stream()
                .map(p -> new CharacterCatalogItem(
                        p.getCharacterId(),
                        p.getRegion().getRegionId(),
                        p.getCharacterName(),
                        p.getCharacterMainImageUrl()
                ))
                .toList();
        return new CharacterCollectionListResponse(items);
    }

    /**
     * 캐릭터 상세 조회
     */
    @Transactional(readOnly = true)
    public CharacterDetailResponse getCharacterInfo(Long profileId, Long characterId) {
        profileRepository.getByProfileId(profileId);

        ProfileCharacter pc =
                profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profileId, characterId);

        if (pc == null) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_NOT_FOUND);
        }

        Character character = characterRepository.getByCharacterId(characterId);
        String videoUrl = videoLocalPath + "/" + character.getCharacterStoryVideoUrl();
        return new CharacterDetailResponse(
                pc.getProfileCharacterId(),
                pc.isSelected(),
                character.getCharacterId(),
                character.getCharacterName(),
                character.getRegion().getRegionId(),
                videoUrl,
                character.getCharacterMainImageUrl(),
                character.getCharacterDescription()
        );
    }

    public Resource getStoryVideoResource(Long characterId) throws Exception {
        Character character = characterRepository.getByCharacterId(characterId);
        Path basePath = Paths.get(videoLocalPath);
        Path filePath = basePath.resolve(character.getCharacterStoryVideoUrl()).normalize();

        UrlResource resource = new UrlResource(filePath.toUri());
        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalArgumentException("영상이 존재하지 않습니다.");
        }
        return resource;
    }

    /**
     * 메인 캐릭터 등록
     */
    @Transactional
    public void changeMainCharacter(Long profileId, Long characterId) {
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
            profileCharacterRepository.save(mainPc);
        }
        pc.setSelected(true);
        profileCharacterRepository.save(pc);
    }

    /**
     * 미보유 캐릭터 1개 랜덤 조회
     */
    @Transactional(readOnly = true)
    public Character getUnlockableCharacter(Long profileId) {
        Profile profile = profileRepository.getByProfileId(profileId);
        Long currentRegionId = profile.getCurrentRegion().getRegionId();

        // currentRegion에 속한 보유/전체 캐릭터 반환
        List<ProfileCharacter> owned = profileCharacterRepository
                .findByProfile_profileIdAndCharacter_Region_RegionId(
                        profileId, currentRegionId);
        Set<Long> ownedIds = new HashSet<>();
        for (ProfileCharacter profileCharacter : owned) {
            ownedIds.add(profileCharacter.getCharacter().getCharacterId());
        }

        List<Character> allCharacters = characterRepository.findByRegion_RegionId(
                currentRegionId);

        List<Character> unlockable = allCharacters.stream()
                .filter(c -> !ownedIds.contains(c.getCharacterId()))
                .toList();

        if (unlockable.isEmpty()) {
            return null;
        }

        int index = ThreadLocalRandom.current().nextInt(unlockable.size());
        return unlockable.get(index);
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
        profileCharacterRepository.save(newCharacter);
    }

    /**
     * 새 캐릭터 추가
     */
    @Transactional
    public void unlockNewCharacter(Long profileId, Long characterId) {
        Profile profile = profileRepository.getByProfileId(profileId);
        Long currentRegionId = profile.getCurrentRegion().getRegionId();

        ProfileCharacter existing =
                profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profileId, characterId);
        if (existing != null) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_ALREADY);
        }

        Character character = characterRepository.getByCharacterId(characterId);

        ProfileCharacter newCharacter = new ProfileCharacter(profile, character);
        profileCharacterRepository.save(newCharacter);

        //현재 위치한 지역의 캐릭터를 모두 구했을 경우 프로필의 지역을 다음 지역으로 변경
        List<ProfileCharacter> owned = profileCharacterRepository
                .findByProfile_profileIdAndCharacter_Region_RegionId(
                        profileId, currentRegionId);

        List<Character> allCharacters = characterRepository.findByRegion_RegionId(
                currentRegionId);

        if (owned.size() == allCharacters.size()) {
            profile.updateCurrentRegion(regionRepository.getByRegionId(currentRegionId + 1L));
            profileRepository.save(profile);
        }
        profileRepository.save(profile);
    }
}
