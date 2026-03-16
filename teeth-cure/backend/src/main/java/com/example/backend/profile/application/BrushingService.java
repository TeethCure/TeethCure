package com.example.backend.profile.application;

import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.ProfileExceptionCode;
import com.example.backend.profile.domain.BrushingLog;
import com.example.backend.profile.domain.BrushingLogRepository;
import com.example.backend.profile.domain.Profile;
import com.example.backend.profile.domain.ProfileCharacter;
import com.example.backend.profile.domain.ProfileCharacterRepository;
import com.example.backend.profile.domain.ProfileRepository;
import com.example.backend.profile.presentation.dto.BrushingDtos.BrushingLogCreateRequest;
import com.example.backend.profile.presentation.dto.BrushingDtos.BrushingLogCreateResponse;
import com.example.backend.profile.presentation.dto.BrushingDtos.BrushingLogResponse;
import com.example.backend.profile.presentation.dto.BrushingDtos.lastBrushingTime;
import com.example.backend.region.application.CharacterService;
import com.example.backend.region.domain.Character;
import com.example.backend.region.domain.CharacterRepository;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BrushingService {

    private static final long REWARD_COOLTIME_HOURS = 3L;

    private final ProfileRepository profileRepository;
    private final ProfileCharacterRepository profileCharacterRepository;
    private final BrushingLogRepository brushingLogRepository;
    private final CharacterRepository characterRepository;
    private final CharacterService characterService;


    public lastBrushingTime getLastBrushing(Long profileId) {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime brushingTime = profileRepository.getByProfileId(profileId)
                .getLastBrushingAt();
        boolean isRewardAvailable = brushingTime == null
                || brushingTime.isBefore(now.minusHours(REWARD_COOLTIME_HOURS));

        return new lastBrushingTime(brushingTime, isRewardAvailable);
    }

    // 양치 결과 저장 + 보상 로직
    @Transactional
    public BrushingLogCreateResponse createBrushingLog(BrushingLogCreateRequest request) {
        Profile profile = profileRepository.getByProfileId(request.profileId());
        Character character = characterRepository.getByCharacterId(request.characterId());

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastBrushingAt = profile.getLastBrushingAt();

        boolean rewardEligible = lastBrushingAt == null
                || lastBrushingAt.isBefore(now.minusHours(REWARD_COOLTIME_HOURS));

        boolean succeed = request.purificationPercent() == 100;

        // 로그 저장 (성공/실패와 관계 없이 항상 저장)
        BrushingLog log = new BrushingLog(
                profile,
                character,
                succeed,
                request.durationSec(),
                request.purificationPercent()
        );
        brushingLogRepository.save(log);

        boolean rewardGranted = false;
        String message;
        LocalDateTime nextRewardAvailableAt = null;

        if (rewardEligible) {
            // 보상이 가능한 양치라면, 성공/실패와 관계 없이 마지막 양치 시간 갱신
            profileRepository.updateLastBrushingAt(profile.getProfileId(), now);

            if (succeed) {
                // 성공 && 보상 가능 → 캐릭터 보유 처리
                ProfileCharacter pc = profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profile.getProfileId(), character.getCharacterId());
                if (pc != null) {
                    throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_ALREADY);
                }
                rewardGranted = true;
                characterService.unlockNewCharacter(request.profileId(),
                        request.characterId());
                message = "양치가 성공적으로 완료되었고, 보상이 지급되었습니다.";
            } else {
                // 실패지만 보상 쿨타임은 초기화됨
                message = "양치가 완료되었지만 정화 퍼센트가 부족하여 보상이 지급되지 않았습니다.";
            }
            lastBrushingAt = profileRepository.getByProfileId(request.profileId())
                    .getLastBrushingAt();
        } else {
            // 3시간 쿨타임 미충족 → 보상 처리만 스킵
            message = "양치는 완료되었지만 마지막 양치 이후 3시간이 지나지 않아 보상을 획득할 수 없습니다.";

        }

        if (lastBrushingAt != null) {
            nextRewardAvailableAt = lastBrushingAt.plusHours(REWARD_COOLTIME_HOURS)
                    .truncatedTo(ChronoUnit.SECONDS);
        }

        return new BrushingLogCreateResponse(
                succeed,
                rewardGranted,
                rewardEligible,
                message,
                nextRewardAvailableAt
        );
    }

    // 특정 프로필의 브러싱 로그 목록 조회
    @Transactional(readOnly = true)
    public List<BrushingLogResponse> getBrushingLogs(Long profileId) {
        profileRepository.getByProfileId(profileId); // 존재 검증

        return brushingLogRepository.findByProfile_profileIdOrderByCreatedAtDesc(
                        profileId)
                .stream()
                .map(log -> new BrushingLogResponse(
                        log.getBrushingLogId(),
                        log.getCharacter().getCharacterId(),
                        Boolean.TRUE.equals(log.getIsSucceed()),
                        log.getDurationSec(),
                        log.getPurificationPercent(),
                        log.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }
}

