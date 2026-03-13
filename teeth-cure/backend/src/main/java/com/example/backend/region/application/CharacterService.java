package com.example.backend.region.application;

import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.ProfileExceptionCode;
import com.example.backend.profile.domain.Profile;
import com.example.backend.profile.domain.ProfileCharacter;
import com.example.backend.profile.domain.ProfileCharacterRepository;
import com.example.backend.profile.domain.ProfileRepository;
import com.example.backend.region.domain.Character;
import com.example.backend.region.domain.CharacterRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CharacterService {

    private final ProfileRepository profileRepository;
    private final ProfileCharacterRepository profileCharacterRepository;
    private final CharacterRepository characterRepository;

    //해당 프로필이 보유한 캐릭터 ID 목록 조회
    @Transactional(readOnly = true)
    public List<Integer> getProfileCharacters(Long profileId) {
        //프로필 ID 검사
        profileRepository.getByProfileId(profileId);

        List<ProfileCharacter> profileList = profileCharacterRepository.findByProfile_profileId(
                profileId);
        return profileList.stream()
                .map(pc -> pc.getCharacter().getCharacterId())
                .toList();
    }

    //캐릭터 상세 조회
    @Transactional(readOnly = true)
    public Character getCharacterInfo(Long profileId, int characterId) {
        profileRepository.getByProfileId(profileId);

        //해당 캐릭터 획득 여부 확인
        ProfileCharacter pc =
                profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profileId, characterId);

        if (pc == null) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_NOT_FOUND);
        }

        return characterRepository.getByCharacterId(characterId);
    }

    //메인 캐릭터 등록
    @Transactional
    public void changeMainCharacter(Long profileId, int characterId) {
        profileRepository.getByProfileId(profileId);

        ProfileCharacter pc =
                profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profileId, characterId);
        if (pc == null) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_NOT_FOUND);
        }

        //기존 메인 캐릭터 설정 해제
        ProfileCharacter mainPc =
                profileCharacterRepository.findByProfile_profileIdAndIsSelectedTrue(profileId);
        mainPc.setSelected(false);
        pc.setSelected(true);
    }

    //해금 대상 캐릭터 ID 목록 조회
    @Transactional(readOnly = true)
    public List<Integer> getUnlockableCharacters(Long profileId) {
        profileRepository.getByProfileId(profileId);

        List<ProfileCharacter> owned = profileCharacterRepository.findByProfile_profileId(
                profileId);
        Set<Integer> ownedIds = new HashSet<>();
        for (ProfileCharacter pc : owned) {
            ownedIds.add(pc.getCharacter().getCharacterId());
        }

        List<Character> allCharacters = characterRepository.findAll();

        return allCharacters.stream()
                .map(Character::getCharacterId)
                .filter(id -> !ownedIds.contains(id))
                .toList();
    }

    //기본 캐릭터 해금(프로필 생성 시 호출)
    @Transactional
    public ProfileCharacter unlockNewCharacter(Long profileId) {
        Profile profile = profileRepository.getByProfileId(profileId);
        Character character = characterRepository.getByIsDefaultTrue();

        ProfileCharacter newCharacter = new ProfileCharacter(profile, character);
        return profileCharacterRepository.save(newCharacter);
    }

    //새 캐릭터 해금
    @Transactional
    public ProfileCharacter unlockNewCharacter(Long profileId, int characterId) {
        Profile profile = profileRepository.getByProfileId(profileId);

        ProfileCharacter pc =
                profileCharacterRepository.findByProfile_profileIdAndCharacter_characterId(
                        profileId, characterId);
        if (pc != null) {
            throw new GlobalException(ProfileExceptionCode.PROFILE_CHARACTER_ALREADY);
        }

        Character character = characterRepository.getByCharacterId(characterId);

        ProfileCharacter newCharacter = new ProfileCharacter(profile, character);
        return profileCharacterRepository.save(newCharacter);
    }
}
