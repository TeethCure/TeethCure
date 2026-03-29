package com.example.backend.region.presentation;

import com.example.backend.region.application.CharacterService;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterCollectionListResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.CharacterDetailResponse;
import com.example.backend.region.presentation.dto.CharacterDtos.MainCharacterSelectRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/collections")
public class CharacterController {

    private final CharacterService characterService;

    /**
     * 도감 전체 조회
     */
    @GetMapping("/all")
    public ResponseEntity<CharacterCollectionListResponse> getProfileCharacters(
            @RequestParam @Valid Long profileId) {
        CharacterCollectionListResponse response = characterService.getProfileCharacters(profileId);
        return ResponseEntity.ok(response);
    }

    /**
     * 캐릭터 상세 조회
     */
    @GetMapping("/detail")
    public ResponseEntity<CharacterDetailResponse> getCharacterInfo(
            @RequestParam @Valid Long profileId,
            @RequestParam @Valid Long characterId
    ) {
        CharacterDetailResponse response = characterService.getCharacterInfo(profileId,
                characterId);
        return ResponseEntity.ok(response);
    }

    // 캐릭터 스토리 영상 조회
    @GetMapping(value = "/{characterId}/story-video", produces = "video/mp4")
    public ResponseEntity<Resource> getStoryVideo(@PathVariable Long characterId) throws Exception {
        Resource resource = characterService.getStoryVideoResource(characterId);

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("video/mp4"))
                .body(resource);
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
}
