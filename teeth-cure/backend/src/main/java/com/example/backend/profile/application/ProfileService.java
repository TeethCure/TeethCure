package com.example.backend.profile.application;

import com.example.backend.account.domain.Account;
import com.example.backend.account.domain.AccountRepository;
import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.AccountExceptionCode;
import com.example.backend.global.exception.errorcode.ProfileExceptionCode;
import com.example.backend.profile.domain.Profile;
import com.example.backend.profile.domain.ProfileRepository;
import com.example.backend.region.application.CharacterService;
import com.example.backend.region.domain.RegionRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private static final int MAX_PROFILE_PER_ACCOUNT = 3;

    private final ProfileRepository profileRepository;
    private final AccountRepository accountRepository;
    private final CharacterService characterService;
    private final RegionRepository regionRepository;

    @Transactional(readOnly = true)
    public List<Profile> getProfilesByAccountId(Long accountId) {
        return profileRepository.findByAccount_Id(accountId);
    }

    @Transactional
    public Profile createProfile(Long accountId, String profileName, LocalDate birthDate) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new GlobalException(AccountExceptionCode.ACCOUNT_NOT_FOUND));

        long profileCount = profileRepository.countByAccount_Id(accountId);
        if (profileCount >= MAX_PROFILE_PER_ACCOUNT) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_LIMIT_EXCEEDED);
        }

        Profile profile = new Profile(account, profileName, birthDate);
        profile.updateCurrentRegion(regionRepository.getByRegionId(1L));
        profileRepository.save(profile);
        characterService.unlockDefaultCharacter(profile.getProfileId());

        return profile;
    }

    @Transactional
    public Profile updateProfile(Long profileId, String profileName, LocalDate birthDate) {
        Profile profile = profileRepository.getByProfileId(profileId);
        profile.updateProfile(profileName, birthDate);
        return profileRepository.save(profile);
    }

    @Transactional
    public void completeTutorial(Long profileId) {
        Profile profile = profileRepository.getByProfileId(profileId);
        profile.updateTutorial();
        profileRepository.save(profile);
    }
}

