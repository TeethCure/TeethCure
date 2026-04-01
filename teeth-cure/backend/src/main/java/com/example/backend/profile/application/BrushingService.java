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
import com.example.backend.profile.presentation.dto.BrushingDtos.BrushingSessionResponse;
import com.example.backend.profile.presentation.dto.BrushingDtos.lastBrushingTime;
import com.example.backend.region.application.CharacterService;
import com.example.backend.region.domain.Character;
import com.example.backend.region.domain.CharacterRepository;
import java.time.LocalDateTime;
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

    @Transactional
    public BrushingSessionResponse createBrushingSession(Long profileId) {
        Profile profile = profileRepository.getByProfileId(profileId);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastBrushingAt = profile.getLastBrushingAt();

        boolean RewardAvailable = lastBrushingAt == null
                || lastBrushingAt.isBefore(now.minusHours(REWARD_COOLTIME_HOURS));

        // TODO: 테스트용, 검증 완료 후 삭제
        RewardAvailable = true;

        ProfileCharacter mainPc =
                profileCharacterRepository.findByProfile_profileIdAndIsSelectedTrue(profileId);
        Character main = mainPc.getCharacter();
        Character rescue = null;

        if (RewardAvailable) {
            rescue = characterService.getUnlockableCharacter(profileId);
        }

        Long rescueCharacterId = rescue != null ? rescue.getCharacterId()
                : null;
        String rescueCharacterMainImageUrl = rescue != null
                ? rescue.getCharacterMainImageUrl()
                : null;
        boolean canRescue = rescue != null;

        BrushingSessionResponse response = new BrushingSessionResponse(
                profileId,
                main.getCharacterId(),
                main.getCharacterMainImageUrl(),
                rescueCharacterId,
                rescueCharacterMainImageUrl,
                canRescue
        );

        return response;
    }


    // 양치 결과 저장 + 보상 로직
    @Transactional
    public BrushingLogCreateResponse createBrushingLog(BrushingLogCreateRequest request) {
        Profile profile = profileRepository.getByProfileId(request.profileId());
        Character character = characterRepository.getByCharacterId(request.characterId());

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastBrushingAt = profile.getLastBrushingAt();

        boolean RewardAvailable = lastBrushingAt == null
                || lastBrushingAt.isBefore(now.minusHours(REWARD_COOLTIME_HOURS));

        boolean succeed = request.purificationPercent() == 100;

        // TODO: 테스트용, 검증 완료 후 삭제
        RewardAvailable = true;

        // 로그 저장 (성공/실패와 관계 없이 항상 저장)
        BrushingLog log = new BrushingLog(
                profile,
                character,
                succeed,
                request.durationSec(),
                request.purificationPercent()
        );
        brushingLogRepository.save(log);

        if (RewardAvailable) {
            // 보상이 가능한 양치라면, 성공/실패와 관계 없이 마지막 양치 시간 갱신
            profileRepository.updateLastBrushingAt(profile.getProfileId(), now);

            if (succeed) {
                // 성공 && 보상 가능 → 캐릭터 보유 처리
                ProfileCharacter pc = profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profile.getProfileId(), character.getCharacterId());
                if (pc != null) {
                    throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_ALREADY);
                }
                characterService.unlockNewCharacter(request.profileId(),
                        request.characterId());
            }
            lastBrushingAt = profileRepository.getByProfileId(request.profileId())
                    .getLastBrushingAt();
        }

        return new BrushingLogCreateResponse(
                log.getBrushingLogId(),
                succeed,
                RewardAvailable,
                lastBrushingAt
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

