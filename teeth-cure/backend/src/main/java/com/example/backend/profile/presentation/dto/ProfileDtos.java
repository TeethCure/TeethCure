package com.example.backend.profile.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ProfileDtos {

    //프로필 생성 요청
    public record ProfileCreateRequest(
            @NotBlank(message = "프로필 이름은 필수 입력값입니다.")
            String profileName,

            @NotNull(message = "생년월일은 필수 입력값입니다.")
            @Past(message = "생년월일은 과거 날짜여야 합니다.")
            LocalDate birthDate
    ) {

    }

    //프로필 수정 요청
    public record ProfileUpdateRequest(
            @NotNull(message = "프로필 ID는 필수 입력값입니다.")
            Long profileId,
            @NotBlank(message = "프로필 이름은 필수 입력값입니다.")
            String profileName,
            @NotNull(message = "생년월일은 필수 입력값입니다.")
            @Past(message = "생년월일은 과거 날짜여야 합니다.")
            LocalDate birthDate
    ) {

    }

    public record TutorialCompleteRequest(
            @NotNull(message = "프로필 ID는 필수 입력값입니다.")
            Long profileId
    ) {

    }

    //단일 프로필 응답
    public record ProfileResponse(
            Long profileId,
            String profileName,
            LocalDate birthDate,
            LocalDateTime lastBrushingAt,
            boolean tutorialDone
    ) {

    }

    public record ProfileItem(
            Long profileId,
            String profileName,
            LocalDate birthDate
    ) {

    }

    //프로필 목록 응답
    public record ProfileListResponse(
            List<ProfileItem> profiles
    ) {

    }
}

