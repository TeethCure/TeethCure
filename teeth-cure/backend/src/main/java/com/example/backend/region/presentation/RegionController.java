package com.example.backend.region.presentation;

import com.example.backend.region.application.RegionService;
import com.example.backend.region.presentation.dto.RegionDtos.RegionMainStoryResponse;
import com.example.backend.region.presentation.dto.RegionDtos.RegionProgressResponse;
import com.example.backend.region.presentation.dto.RegionDtos.RegionUnlockableCharactersResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/regions")
public class RegionController {

    private final RegionService regionService;

    /**
     * 각 월드별 진행도: unlockedCharacterCount, totalCharacterNumber, isCleared
     */
    @GetMapping("/{profileId}")
    public ResponseEntity<RegionProgressResponse> getProgress(
            @PathVariable Long profileId
    ) {
        RegionProgressResponse response = regionService.getProgress(profileId);
        return ResponseEntity.ok(response);
    }

    /**
     * 해당 구역 메인 스토리 정보
     */
    @GetMapping("/{regionId}/main-story")
    public ResponseEntity<RegionMainStoryResponse> getMainStory(
            @PathVariable Long regionId
    ) {
        RegionMainStoryResponse response = regionService.getMainStory(regionId);
        return ResponseEntity.ok(response);
    }

    /**
     * 해당 월드에서 미해금 캐릭터 ID 목록
     */
    @GetMapping("/{profileId}/{regionId}/unlockable-characters")
    public ResponseEntity<RegionUnlockableCharactersResponse> getUnlockableCharacters(
            @PathVariable Long regionId,
            @PathVariable Long profileId
    ) {
        RegionUnlockableCharactersResponse response =
                regionService.getUnlockableCharactersByRegion(profileId, regionId);
        return ResponseEntity.ok(response);
    }
}
