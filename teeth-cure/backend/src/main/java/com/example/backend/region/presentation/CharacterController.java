package com.example.backend.region.presentation;

import com.example.backend.profile.domain.ProfileCharacter;
import com.example.backend.region.application.CharacterService;
import com.example.backend.region.domain.Character;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterInfoResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterListResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.profileCharacterResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/collections")
public class CharacterController {

    private final CharacterService characterService;

    //도감 전체 조회
    @GetMapping("/{profileId}")
    public ResponseEntity<CharacterListResponse> getProfileCharacters(
            @PathVariable Long profileId) {
        List<Integer> response = characterService.getProfileCharacters(profileId);
        return ResponseEntity.ok(new CharacterListResponse(response));
    }

    //캐릭터 상세 조회
    @GetMapping("/{profileId}/{characterId}")
    public ResponseEntity<CharacterInfoResponse> getCharacterInfo(
            @PathVariable("profileId") Long profileId,
            @PathVariable("characterId") int characterId
    ) {
        Character character = characterService.getCharacterInfo(profileId, characterId);
        CharacterInfoResponse response = new CharacterInfoResponse(
                character.getRegion().getRegionName(),
                character.getCharacterName(),
                character.getCharacterStoryVideoUrl(),
                character.getCharacterMainImageUrl()
        );
        return ResponseEntity.ok(response);
    }

    //메인 캐릭터 변경
    @PutMapping("/{profileId}/{characterId}/select")
    public ResponseEntity<Void> changeMainCharacter(
            @PathVariable("profileId") Long profileId,
            @PathVariable("characterId") int characterId
    ) {
        characterService.changeMainCharacter(profileId, characterId);
        return ResponseEntity.noContent().build();
    }

    //구출하지 않은 캐릭터 목록 조회
    @GetMapping("/{profileId}/unlockable")
    public ResponseEntity<CharacterListResponse> getUnlockableCharacters(
            @PathVariable Long profileId
    ) {
        List<Integer> ids = characterService.getUnlockableCharacters(profileId);
        return ResponseEntity.ok(new CharacterListResponse(ids));
    }


    //캐릭터 추가(테스트용. 서비스 단계에서는 brushing 도메인에서 캐릭터 추가)
    @PostMapping("/{profileId}/{characterId}/unlock")
    public ResponseEntity<profileCharacterResponse> unlockCharacter(
            @PathVariable("profileId") Long profileId,
            @PathVariable("characterId") int characterId
    ) {
        ProfileCharacter character = characterService.unlockNewCharacter(
                profileId,
                characterId
        );

        profileCharacterResponse response = new profileCharacterResponse(
                character.getProfileCharacterId(),
                character.getProfile().getProfileId(),
                character.getCharacter().getCharacterId(),
                character.isSelected()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
