package com.example.backend.profile.presentation.dto;

import java.time.LocalDateTime;
import java.util.List;

public class PhotoDtos {

    // 단일 사진 응답
    public record PhotoResponse(
            Integer photoId,
            Long profileId,
            Long brushingLogId,
            String photoUrl,
            LocalDateTime createdAt
    ) {

    }

    // 사진 목록 응답
    public record PhotoListResponse(
            List<PhotoResponse> photos
    ) {

    }
}

