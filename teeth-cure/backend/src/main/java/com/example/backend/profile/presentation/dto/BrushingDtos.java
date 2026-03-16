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
            Integer characterId,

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

    // 양치 결과 저장 응답
    public record BrushingLogCreateResponse(
            boolean succeed,           // purification_percent == 100 여부
            boolean rewardGranted,     // 캐릭터 보상 지급 여부
            boolean rewardEligible,    // 이번 양치가 보상 가능 상태였는지 (3시간 쿨타임 기준)
            String message,            // 프론트에 표시할 안내 메시지
            LocalDateTime nextRewardAvailableAt // 다음 보상 가능 시각 (쿨타임 미충족 시)
    ) {

    }

    // 단일 브러싱 로그 응답
    public record BrushingLogResponse(
            Long brushingLogId,
            Integer characterId,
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

