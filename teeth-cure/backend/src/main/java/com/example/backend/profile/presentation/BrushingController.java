package com.example.backend.profile.presentation;

import static com.example.backend.profile.presentation.dto.BrushingDtos.BrushingLogCreateRequest;
import static com.example.backend.profile.presentation.dto.BrushingDtos.BrushingLogCreateResponse;
import static com.example.backend.profile.presentation.dto.BrushingDtos.BrushingLogListResponse;

import com.example.backend.profile.application.BrushingService;
import com.example.backend.profile.presentation.dto.BrushingDtos.BrushingSessionResponse;
import com.example.backend.profile.presentation.dto.BrushingDtos.lastBrushingTime;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/brushing")
public class BrushingController {

    private final BrushingService brushingService;

    @GetMapping("/ready")
    public ResponseEntity<BrushingSessionResponse> getBrushingSession(
            @RequestParam @Valid Long profileId
    ) {
        return ResponseEntity.ok(brushingService.createBrushingSession(profileId));
    }

    //해당 프로필의 마지막 양치 시간 조회
    @GetMapping("/status/{profileId}")
    public ResponseEntity<lastBrushingTime> getLastBrushing(
            @PathVariable Long profileId
    ) {
        return ResponseEntity.ok(brushingService.getLastBrushing(profileId));
    }

    //양치 결과 저장 + 보상 처리
    @PostMapping("/result")
    public ResponseEntity<BrushingLogCreateResponse> createBrushingLog(
            @Valid @RequestBody BrushingLogCreateRequest request
    ) {
        BrushingLogCreateResponse response = brushingService.createBrushingLog(request);
        return ResponseEntity.ok(response);
    }

    //양치 로그 목록 조회
    @GetMapping("/logs/{profileId}")
    public ResponseEntity<BrushingLogListResponse> getBrushingLogs(
            @PathVariable Long profileId
    ) {
        var logs = brushingService.getBrushingLogs(profileId);
        return ResponseEntity.ok(new BrushingLogListResponse(logs));
    }
}

