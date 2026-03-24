package com.example.backend.profile.presentation;

import static com.example.backend.profile.presentation.dto.ProfileDtos.ProfileCreateRequest;
import static com.example.backend.profile.presentation.dto.ProfileDtos.ProfileListResponse;
import static com.example.backend.profile.presentation.dto.ProfileDtos.ProfileResponse;
import static com.example.backend.profile.presentation.dto.ProfileDtos.ProfileUpdateRequest;

import com.example.backend.auth.Auth;
import com.example.backend.profile.application.ProfileService;
import com.example.backend.profile.domain.Profile;
import com.example.backend.profile.presentation.dto.ProfileDtos.ProfileItem;
import com.example.backend.profile.presentation.dto.ProfileDtos.TutorialCompleteRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService profileService;

    //전체 프로필 조회
    @GetMapping
    public ResponseEntity<ProfileListResponse> getProfiles(
            @Auth Long accountId
    ) {
        List<Profile> profiles = profileService.getProfilesByAccountId(accountId);
        List<ProfileItem> responses = profiles.stream()
                .map(p -> new ProfileItem(
                        p.getProfileId(),
                        p.getProfileName()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ProfileListResponse(responses));
    }

    // 프로필 생성
    @PostMapping
    public ResponseEntity<ProfileResponse> createProfile(
            @Auth Long accountId,
            @RequestBody @Valid ProfileCreateRequest request
    ) {
        Profile profile = profileService.createProfile(
                accountId,
                request.profileName(),
                request.birthDate()
        );

        ProfileResponse response = new ProfileResponse(
                profile.getProfileId(),
                profile.getProfileName(),
                profile.getBirthDate(),
                profile.getLastBrushingAt(),
                profile.isTutorialDone()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 프로필 정보 수정 (이름/생년월일)
    @PutMapping("/{profileId}")
    public ResponseEntity<ProfileResponse> updateProfile(
            @PathVariable Long profileId,
            @RequestBody @Valid ProfileUpdateRequest request
    ) {
        Profile profile = profileService.updateProfile(
                profileId,
                request.profileName(),
                request.birthDate()
        );

        ProfileResponse response = new ProfileResponse(
                profile.getProfileId(),
                profile.getProfileName(),
                profile.getBirthDate(),
                profile.getLastBrushingAt(),
                profile.isTutorialDone()
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{profileId}/tutorial")
    public ResponseEntity<Void> completeTutorial(
            @RequestBody @Valid TutorialCompleteRequest request
    ) {
        profileService.completeTutorial(request.profileId());
        return ResponseEntity.noContent().build();
    }
}

