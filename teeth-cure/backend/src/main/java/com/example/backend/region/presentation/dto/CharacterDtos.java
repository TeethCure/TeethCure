package com.example.backend.region.presentation.dto;

import java.util.List;

public class CharacterDtos {

    public record CharacterInfoResponse(
            String region,

            String characterName,

            String characterStoryVideoUrl,

            String characterMainImageUrl
    ) {

    }

    public record CharacterListResponse(
            List<Integer> characterId
    ) {

    }

    public record profileCharacterResponse(
            Long profileCharacterId,

            Long profileId,

            int characterId,

            boolean isSelected
    ) {

    }
}

