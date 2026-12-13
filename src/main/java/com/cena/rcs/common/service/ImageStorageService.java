package com.cena.rcs.common.service;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {
    /**
     * 파일을 저장하고 클라이언트에서 접근할 수 있는 URL/경로 문자열을 반환한다.
     * 파일이 없거나 비어 있으면 null을 반환한다.
     */
    String store(MultipartFile file, String subDir);

    void delete(String filePathOrUrl);
}