package com.example.backend.region.presentation;

import com.example.backend.region.application.CharacterService;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterCollectionListResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterDetailResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.MainCharacterSelectRequest;
import com.example.backend.region.presentation.dto.CharacterDtos.UnlockableCharacterResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/collections")
public class CharacterController {

    private final CharacterService characterService;

    /**
     * 도감 전체 조회
     */
    @GetMapping("/{profileId}")
    public ResponseEntity<CharacterCollectionListResponse> getProfileCharacters(
            @PathVariable Long profileId) {
        CharacterCollectionListResponse response = characterService.getProfileCharacters(profileId);
        return ResponseEntity.ok(response);
    }

    /**
     * 캐릭터 상세 조회
     */
    @GetMapping("/{profileId}/{characterId}")
    public ResponseEntity<CharacterDetailResponse> getCharacterInfo(
            @PathVariable("profileId") Long profileId,
            @PathVariable("characterId") Long characterId
    ) {
        CharacterDetailResponse response = characterService.getCharacterInfo(profileId,
                characterId);
        return ResponseEntity.ok(response);
    }

    /**
     * 메인 캐릭터 변경
     */
    @PutMapping("/select")
    public ResponseEntity<Void> changeMainCharacter(
            @Valid @RequestBody MainCharacterSelectRequest request
    ) {
        characterService.changeMainCharacter(request.profileId(), request.characterId());
        return ResponseEntity.noContent().build();
    }

    /**
     * 미보유 캐릭터 1개 랜덤 조회
     */
    @GetMapping("/{profileId}/unlockable")
    public ResponseEntity<UnlockableCharacterResponse> getUnlockableCharacter(
            @PathVariable Long profileId
    ) {
        return characterService.getUnlockableCharacter(profileId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NO_CONTENT));
    }
}
