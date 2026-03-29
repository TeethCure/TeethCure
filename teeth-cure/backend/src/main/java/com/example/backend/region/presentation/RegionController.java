package com.example.backend.region.presentation;

import com.example.backend.region.application.RegionService;
import com.example.backend.region.presentation.dto.RegionDtos.RegionMainStoryResponse;
import com.example.backend.region.presentation.dto.RegionDtos.RegionProgressResponse;
import com.example.backend.region.presentation.dto.RegionDtos.RegionUnlockableCharactersResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/regions")
public class RegionController {

    private final RegionService regionService;

    //월드별 진행도 조회
    @GetMapping("/progress")
    public ResponseEntity<RegionProgressResponse> getProgress(
            @RequestParam @Valid Long profileId
    ) {
        RegionProgressResponse response = regionService.getProgress(profileId);
        return ResponseEntity.ok(response);
    }

    //해당 월드 메인 스토리 조회
    @GetMapping("/story")
    public ResponseEntity<RegionMainStoryResponse> getMainStory(
            @RequestParam @Valid Long regionId
    ) {
        RegionMainStoryResponse response = regionService.getMainStory(regionId);
        return ResponseEntity.ok(response);
    }

    //해당 월드 캐릭터들 소지 여부 조회
    @GetMapping("/chars")
    public ResponseEntity<RegionUnlockableCharactersResponse> getUnlockableCharacters(
            @RequestParam @Valid Long regionId,
            @RequestParam @Valid Long profileId
    ) {
        RegionUnlockableCharactersResponse response =
                regionService.getUnlockableCharactersByRegion(profileId, regionId);
        return ResponseEntity.ok(response);
    }
}
