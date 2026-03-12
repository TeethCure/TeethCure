package com.example.backend.profile.application;

import com.example.backend.account.domain.Account;
import com.example.backend.account.domain.AccountRepository;
import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.AccountExceptionCode;
import com.example.backend.global.exception.errorcode.ProfileExceptionCode;
import com.example.backend.profile.domain.Profile;
import com.example.backend.profile.domain.ProfileRepository;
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
        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updateProfile(Long profileId, String profileName, LocalDate birthDate) {
        if (!profileRepository.existsById(profileId)) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_NOT_FOUND);
        }

        Profile profile = profileRepository.getByProfileId(profileId);
        profile.setProfileName(profileName);
        profile.setBirthDate(birthDate);
        return profileRepository.save(profile);
    }

    @Transactional
    public void tutorialClear(Long profileId) {
        if (!profileRepository.existsById(profileId)) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_NOT_FOUND);
        }

        Profile profile = profileRepository.getByProfileId(profileId);
        profile.setTutorialDone(true);
        profileRepository.save(profile);
    }
}

