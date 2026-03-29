package com.example.backend.profile.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.List;

public class BrushingDtos {

    // 양치 결과 저장 요청
    public record BrushingLogCreateRequest(
            @NotNull(message = "프로필 ID는 필수 입력값입니다.")
            @Positive(message = "프로필 ID는 양수여야 합니다.")
            Long profileId,

            @NotNull(message = "캐릭터 ID는 필수 입력값입니다.")
            @Positive(message = "캐릭터 ID는 양수여야 합니다.")
            Long characterId,

            @NotNull(message = "양치 시간(초)은 필수 입력값입니다.")
            @Positive(message = "양치 시간(초)는 양수여야 합니다.")
            Integer durationSec,

            @NotNull(message = "정화 퍼센트는 필수 입력값입니다.")
            @Positive(message = "정화 퍼센트는 양수여야 합니다.")
            Integer purificationPercent
    ) {

    }

    public record lastBrushingTime(
            LocalDateTime lastBrushingAt,
            boolean isRewardAvailable

    ) {

    }

    public record BrushingSessionResponse(
            Long profileId,
            Long mainCharacterId,
            String mainCharacterMainImageUrl,
            Long rescueCharacterId,
            String rescueCharactedMainImageUrl,
            boolean canRescue
    ) {

    }


    // 양치 결과 저장 응답
    public record BrushingLogCreateResponse(
            Long brushingLogId,
            boolean succeed,           // purification_percent == 100 여부
            boolean RewardAvailable,    // 이번 양치가 보상 가능 상태였는지 (3시간 쿨타임 기준)
            LocalDateTime lastBrushingAt // 마지막 양치 시간(보상 획득 가능 양치 기준)
    ) {

    }

    // 단일 브러싱 로그 응답
    public record BrushingLogResponse(
            Long brushingLogId,
            Long characterId,
            boolean succeed,
            Integer durationSec,
            Integer purificationPercent,
            LocalDateTime createdAt
    ) {

    }

    // 브러싱 로그 목록 응답
    public record BrushingLogListResponse(
            List<BrushingLogResponse> logs
    ) {

    }
}

