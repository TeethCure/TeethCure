package com.example.backend.profile.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.List;

public class PhotoDtos {

    // 사진 업로드 요청 (모바일에서 사진 업로드 후 URL 전달)
    public record PhotoCreateRequest(
            @NotNull(message = "프로필 ID는 필수 입력값입니다.")
            @Positive(message = "프로필 ID는 양수여야 합니다.")
            Long profileId,

            @NotNull(message = "양치 로그 ID는 필수 입력값입니다.")
            @Positive(message = "양치 로그 ID는 양수여야 합니다.")
            Long brushingLogId,

            @NotBlank(message = "사진 URL은 필수 입력값입니다.")
            String photoUrl
    ) {
    }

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

