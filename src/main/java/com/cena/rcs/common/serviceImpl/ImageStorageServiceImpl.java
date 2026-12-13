package com.cena.rcs.common.serviceImpl;

import com.cena.rcs.common.service.ImageStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class ImageStorageServiceImpl implements ImageStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final Path rootLocation;
    private final String urlPrefix;

    public ImageStorageServiceImpl(
            @Value("${app.storage.local-dir:uploads}") String localDir,
            @Value("${app.storage.url-prefix:/images}") String urlPrefix
    ) {
        this.rootLocation = Paths.get(localDir).toAbsolutePath().normalize();
        this.urlPrefix = urlPrefix.endsWith("/") ? urlPrefix.substring(0, urlPrefix.length() - 1) : urlPrefix;
    }

    @Override
    public String store(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : ""
        );
        String ext = extractAndValidateExtension(originalFilename);

        String cleanSubDir = (subDir == null || subDir.isBlank())
                ? ""
                : subDir.replaceAll("^/+|/+$", "");

        Path targetDir = cleanSubDir.isEmpty()
                ? rootLocation
                : rootLocation.resolve(cleanSubDir).normalize();

        // 경로 이탈(../) 방지
        if (!targetDir.startsWith(rootLocation)) {
            throw new IllegalArgumentException("잘못된 저장 경로입니다.");
        }

        String storedFilename = UUID.randomUUID() + "." + ext;
        Path targetFile = targetDir.resolve(storedFilename).normalize();

        if (!targetFile.startsWith(targetDir)) {
            throw new IllegalArgumentException("잘못된 파일명입니다.");
        }

        try {
            Files.createDirectories(targetDir);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("이미지 저장에 실패했습니다.", e);
        }

        return cleanSubDir.isEmpty()
                ? urlPrefix + "/" + storedFilename
                : urlPrefix + "/" + cleanSubDir + "/" + storedFilename;
    }
    @Override
    public void delete(String filePathOrUrl) {
        if (filePathOrUrl == null || filePathOrUrl.isBlank()) {
            return;
        }

        String relativePath = filePathOrUrl.trim();
        if (relativePath.startsWith(urlPrefix)) {
            relativePath = relativePath.substring(urlPrefix.length());
        }
        relativePath = relativePath.replaceFirst("^/+", "");
        if (relativePath.isBlank()) {
            return;
        }

        Path targetFile = rootLocation.resolve(relativePath).normalize();
        if (!targetFile.startsWith(rootLocation)) {
            throw new IllegalArgumentException("잘못된 파일 경로입니다.");
        }

        try {
            Files.deleteIfExists(targetFile);
        } catch (IOException e) {
            throw new IllegalStateException("이미지 삭제에 실패했습니다.", e);
        }
    }
    private String extractAndValidateExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            throw new IllegalArgumentException("확장자가 없는 파일은 업로드할 수 없습니다.");
        }
        String ext = filename.substring(dotIndex + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("지원하지 않는 이미지 형식입니다: " + ext);
        }
        return ext;
    }
}