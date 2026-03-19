package com.example.backend.profile.presentation;

import static com.example.backend.profile.presentation.dto.PhotoDtos.PhotoListResponse;

import com.example.backend.profile.application.PhotoService;
import com.example.backend.profile.presentation.dto.PhotoDtos.PhotoResponse;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/photos")
public class PhotoController {

    private final PhotoService photoService;

    // 사진 업로드 (멀티파트 파일 업로드)
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PhotoResponse> uploadPhotoFile(
            @RequestPart("file") MultipartFile file,
            @RequestParam Long profileId,
            @RequestParam Long brushingLogId
    ) {
        PhotoResponse response = photoService.createPhoto(file, profileId, brushingLogId);
        return ResponseEntity.ok(response);
    }

    // 사진 목록 조회: profileId 필수, brushingLogId 선택
    @GetMapping
    public ResponseEntity<PhotoListResponse> getPhotos(
            @RequestParam Long profileId,
            @RequestParam(required = false) Long brushingLogId
    ) {
        List<PhotoResponse> photos = photoService.getPhotos(profileId, brushingLogId);
        return ResponseEntity.ok(new PhotoListResponse(photos));
    }

    // 특정 날짜(캘린더 선택 기준)의 양치 로그를 기준으로 사진 조회
    @GetMapping("/by-date")
    public ResponseEntity<PhotoListResponse> getPhotosByDate(
            @RequestParam Long profileId,
            @RequestParam LocalDate date
    ) {
        List<PhotoResponse> photos = photoService.getPhotosByDate(profileId, date);
        return ResponseEntity.ok(new PhotoListResponse(photos));
    }
}

