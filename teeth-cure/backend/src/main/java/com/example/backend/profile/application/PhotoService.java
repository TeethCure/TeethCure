package com.example.backend.profile.application;

import com.example.backend.profile.domain.BrushingLog;
import com.example.backend.profile.domain.BrushingLogRepository;
import com.example.backend.profile.domain.Photo;
import com.example.backend.profile.domain.PhotoRepository;
import com.example.backend.profile.domain.Profile;
import com.example.backend.profile.domain.ProfileRepository;
import com.example.backend.profile.presentation.dto.PhotoDtos.PhotoResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class PhotoService {

    private final ProfileRepository profileRepository;
    private final BrushingLogRepository brushingLogRepository;
    private final PhotoRepository photoRepository;

    @Transactional
    public PhotoResponse createPhoto(MultipartFile file, Long profileId, Long brushingLogId) {
        Profile profile = profileRepository.getByProfileId(profileId);
        BrushingLog brushingLog = brushingLogRepository.findById(brushingLogId)
                .orElseThrow(() -> new IllegalArgumentException("양치 로그가 존재하지 않습니다."));

        if (file.isEmpty()) {
            throw new IllegalArgumentException("업로드할 파일이 없습니다.");
        }

        // TODO: 실제 운영 경로/도메인에 맞게 변경 필요
        String uploadDir = "C:/SSAFY/photos";
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String storedFileName = UUID.randomUUID() + extension;
        Path dirPath = Paths.get(uploadDir);
        Path filePath = dirPath.resolve(storedFileName);

        try {
            Files.createDirectories(dirPath);
            file.transferTo(filePath.toFile());
        } catch (Exception e) {
            throw new IllegalStateException("사진 파일 저장 중 오류가 발생했습니다.", e);
        }

        String photoUrl = uploadDir + "/" + storedFileName;

        Photo photo = new Photo(profile, brushingLog, photoUrl);
        Photo saved = photoRepository.save(photo);

        return new PhotoResponse(
                saved.getPhotoId(),
                profile.getProfileId(),
                brushingLog.getBrushingLogId(),
                saved.getPhotoUrl(),
                saved.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<PhotoResponse> getPhotos(Long profileId, Long brushingLogId) {
        profileRepository.getByProfileId(profileId);

        List<Photo> photos;
        if (brushingLogId != null) {
            photos = photoRepository
                    .findByProfile_profileIdAndBrushingLog_BrushingLogIdOrderByCreatedAtDesc(
                            profileId, brushingLogId);
        } else {
            photos = photoRepository.findByProfile_profileIdOrderByCreatedAtDesc(profileId);
        }

        return photos.stream()
                .map(p -> new PhotoResponse(
                        p.getPhotoId(),
                        p.getProfile().getProfileId(),
                        p.getBrushingLog().getBrushingLogId(),
                        p.getPhotoUrl(),
                        p.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PhotoResponse> getPhotosByDate(Long profileId, LocalDate date) {
        profileRepository.getByProfileId(profileId);

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<BrushingLog> logs = brushingLogRepository
                .findByProfile_profileIdAndCreatedAtBetweenOrderByCreatedAtAsc(
                        profileId, start, end);
        if (logs.isEmpty()) {
            return List.of();
        }

        List<Photo> photos = photoRepository
                .findByProfile_profileIdAndBrushingLogInOrderByCreatedAtDesc(profileId, logs);

        return photos.stream()
                .map(p -> new PhotoResponse(
                        p.getPhotoId(),
                        p.getProfile().getProfileId(),
                        p.getBrushingLog().getBrushingLogId(),
                        p.getPhotoUrl(),
                        p.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }
}

