package com.example.backend.region.application;

import com.example.backend.profile.domain.ProfileCharacter;
import com.example.backend.profile.domain.ProfileCharacterRepository;
import com.example.backend.profile.domain.ProfileRepository;
import com.example.backend.region.domain.Character;
import com.example.backend.region.domain.CharacterRepository;
import com.example.backend.region.domain.Region;
import com.example.backend.region.domain.RegionRepository;
import com.example.backend.region.presentation.dto.RegionDtos.RegionMainStoryResponse;
import com.example.backend.region.presentation.dto.RegionDtos.RegionProgressItemResponse;
import com.example.backend.region.presentation.dto.RegionDtos.RegionProgressResponse;
import com.example.backend.region.presentation.dto.RegionDtos.RegionUnlockableCharactersResponse;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegionService {

    private final ProfileRepository profileRepository;
    private final ProfileCharacterRepository profileCharacterRepository;
    private final RegionRepository regionRepository;
    private final CharacterRepository characterRepository;

    //월드별 진행도: 보유 캐릭터 수, 필요 캐릭터 수 비교로 해금 확인
    @Transactional(readOnly = true)
    public RegionProgressResponse getProgress(Long profileId) {
        profileRepository.getByProfileId(profileId);

        List<Region> regions = regionRepository.findAllByOrderByOrderNumberAsc();
        List<ProfileCharacter> profileCharacters =
                profileCharacterRepository.findByProfile_profileId(profileId);

        // profileCharacters를 regionId별로 한 번만 집계
        Map<Long, Integer> ownedCountByRegionId = new HashMap<>();
        for (ProfileCharacter pc : profileCharacters) {
            Long regionId = pc.getCharacter().getRegion().getRegionId();
            ownedCountByRegionId.merge(regionId, 1, Integer::sum);
        }

        List<RegionProgressItemResponse> items = regions.stream()
                .map(region -> {
                    int unlockedCount = ownedCountByRegionId.getOrDefault(region.getRegionId(), 0);
                    int total = region.getTotalCharacterNumber();
                    boolean isCleared = unlockedCount >= total;
                    return new RegionProgressItemResponse(
                            region.getRegionId(),
                            region.getRegionName(),
                            unlockedCount,
                            total,
                            isCleared
                    );
                })
                .collect(Collectors.toList());

        return new RegionProgressResponse(items);
    }

    //해당 구역의 메인 스토리 정보
    @Transactional(readOnly = true)
    public RegionMainStoryResponse getMainStory(Long regionId) {
        Region region = regionRepository.getByRegionId(regionId);
        return new RegionMainStoryResponse(
                region.getRegionId(),
                region.getRegionName(),
                region.getMainStoryUrl(),
                region.getOrderNumber()
        );
    }

    //해당 월드(region)에서 아직 해금하지 않은 캐릭터 ID 목록
    @Transactional(readOnly = true)
    public RegionUnlockableCharactersResponse getUnlockableCharactersByRegion(
            Long profileId,
            Long regionId
    ) {
        profileRepository.getByProfileId(profileId);
        Region region = regionRepository.getByRegionId(regionId);

        List<ProfileCharacter> profileCharacters =
                profileCharacterRepository.findByProfile_profileId(profileId);
        Set<Integer> ownedInRegion = new HashSet<>();
        for (ProfileCharacter pc : profileCharacters) {
            if (pc.getCharacter().getRegion().getRegionId().equals(regionId)) {
                ownedInRegion.add(pc.getCharacter().getCharacterId());
            }
        }

        List<Character> regionCharacters = characterRepository.findByRegion_RegionId(regionId);
        List<Integer> unlockableIds = regionCharacters.stream()
                .map(Character::getCharacterId)
                .filter(id -> !ownedInRegion.contains(id))
                .collect(Collectors.toList());

        return new RegionUnlockableCharactersResponse(
                region.getRegionId(),
                region.getRegionName(),
                unlockableIds
        );
    }
}
