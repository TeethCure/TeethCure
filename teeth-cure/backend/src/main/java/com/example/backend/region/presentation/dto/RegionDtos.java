package com.example.backend.region.presentation.dto;

import java.util.List;

public class RegionDtos {

    /**
     * 진행도 조회: 월드별 보유 캐릭터 수, 필요 수, 오픈 여부
     */
    public record RegionProgressItemResponse(
            Long regionId,
            String regionName,
            int unlockedCharacterCount,
            int totalCharacterNumber,
            boolean isCleared
    ) {

    }

    public record RegionProgressResponse(
            List<RegionProgressItemResponse> regions
    ) {

    }

    /**
     * 해당 구역 메인 스토리 조회
     */
    public record RegionMainStoryResponse(
            Long regionId,
            String regionName,
            String mainStoryUrl,
            int orderNumber
    ) {

    }

    public record RegionCharacterItem(
            Long characterId,
            String characterName,
            String characterMainImageUrl,
            boolean owned
    ) {

    }

    /**
     * 월드별 미해금 캐릭터 ID 목록
     */
    public record RegionUnlockableCharactersResponse(
            Long regionId,
            String regionName,
            List<RegionCharacterItem> characterIds
    ) {

    }
}
