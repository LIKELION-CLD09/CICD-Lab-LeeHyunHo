package com.lionreserve.storage;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final S3Client s3Client;
    private final String bucket;

    public FileController(
            S3Client s3Client,
            @Value("${storage.s3.bucket}") String bucket) {

        this.s3Client = s3Client;
        this.bucket = bucket;
    }

    // CSRF 토큰 조회
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {

        return Map.of(
                "headerName", token.getHeaderName(),
                "token", token.getToken()
        );
    }

    // 파일 업로드
    @PostMapping("/upload")
    public Map<String, String> upload(
            @RequestParam("file") MultipartFile file) throws IOException {

        String key = UUID.randomUUID() + "-" + file.getOriginalFilename();

        PutObjectRequest req = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(
                req,
                RequestBody.fromInputStream(
                        file.getInputStream(),
                        file.getSize()
                )
        );

        return Map.of("bucket", bucket, "key", key);
    }

    // 파일 목록 조회
    @GetMapping
    public List<String> list() {

        return s3Client.listObjectsV2(
                        ListObjectsV2Request.builder()
                                .bucket(bucket)
                                .build())
                .contents()
                .stream()
                .map(S3Object::key)
                .toList();
    }

    // 파일 다운로드
    @GetMapping("/{key}")
    public ResponseEntity<byte[]> download(@PathVariable String key) {

        ResponseBytes<GetObjectResponse> obj = s3Client.getObjectAsBytes(
                GetObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .build());

        String ct = obj.response().contentType();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + key + "\"")
                .contentType(ct != null
                        ? MediaType.parseMediaType(ct)
                        : MediaType.APPLICATION_OCTET_STREAM)
                .body(obj.asByteArray());
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> delete(@PathVariable String key) {

    s3Client.deleteObject(
            DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build());

        return ResponseEntity.noContent().build();
    }
}