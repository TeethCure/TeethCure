package com.example.backend.region.presentation.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public class CharacterDtos {

    /**
     * 도감 조회: 보유 캐릭터 단일 아이템 (id, 이름, 메인 이미지)
     */
    public record CharacterCatalogItem(
            Long characterId,
            Long regionId,
            String characterName,
            String characterMainImageUrl
    ) {

    }

    public record CharacterCollectionListResponse(
            List<CharacterCatalogItem> characters
    ) {

    }

    /**
     * 캐릭터 상세 조회 응답
     */
    public record CharacterDetailResponse(
            Long profileCharacterId,
            boolean isSelected,
            Long characterId,
            String characterName,
            Long regionId,
            String characterStoryVideoUrl,
            String characterMainImageUrl,
            String characterDescription
    ) {

    }

    /**
     * 메인 캐릭터 변경 요청
     */
    public record MainCharacterSelectRequest(
            @NotNull Long profileId,
            @NotNull Long characterId
    ) {

    }
}
