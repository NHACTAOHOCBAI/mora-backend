package com.mora.backend.controller;

import com.mora.backend.model.dto.response.ApiResponse;
import com.mora.backend.model.dto.response.DocumentResponse;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.dto.response.DocumentSummary;
import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.entity.Document;
import com.mora.backend.service.DocumentService;
import com.mora.backend.service.impl.DocumentOutlineService;
import com.mora.backend.service.impl.DocumentSummaryService;
import com.mora.backend.service.impl.DocumentArtifactRefreshService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Tag(name = "Document API", description = "Các API liên quan đến quản lý Tài liệu (PDF)")
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentOutlineService outlineService;
    private final DocumentSummaryService summaryService;
    private final DocumentArtifactRefreshService artifactRefresh;

    @PostMapping("/{id}/outline/refresh")
    public ApiResponse<DocumentOutline> refreshOutline(@PathVariable Long id) {
        var result = artifactRefresh.refreshOutline(documentService.getDocumentById(id));
        return ApiResponse.<DocumentOutline>builder().result(result).build();
    }

    @PostMapping("/{id}/summary/refresh")
    public ApiResponse<DocumentSummary> refreshSummary(@PathVariable Long id) {
        var result = artifactRefresh.refreshSummary(documentService.getDocumentById(id));
        return ApiResponse.<DocumentSummary>builder().result(result).build();
    }

    @GetMapping("/{id}/summary")
    public ApiResponse<DocumentSummary> getSummary(@PathVariable Long id) {
        var document = documentService.getDocumentById(id);
        return ApiResponse.<DocumentSummary>builder().result(summaryService.read(document)).build();
    }

    @GetMapping("/{id}/outline")
    public ApiResponse<DocumentOutline> getOutline(@PathVariable Long id) {
        var document = documentService.getDocumentById(id);
        return ApiResponse.<DocumentOutline>builder().result(outlineService.read(document)).build();
    }

    @PostMapping("/upload")
    @Operation(summary = "Tải lên tài liệu PDF mới vào không gian học tập")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @RequestParam("spaceId") Long spaceId,
            @RequestParam("file") MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (file.isEmpty()) {
            throw new AppException(ErrorCode.MISSING_REQUEST_DATA);
        }
        if (fileName == null || !fileName.toLowerCase().endsWith(".pdf")
                || !"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new AppException(ErrorCode.INVALID_FILE_FORMAT);
        }

        Document doc = documentService.uploadDocument(
                spaceId,
                fileName,
                file.getBytes(),
                file.getContentType()
        );

        DocumentResponse response = convertToResponse(doc);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<DocumentResponse>builder()
                        .message("Tải lên tài liệu thành công")
                        .result(response)
                        .build()
        );
    }

    @PostMapping("/{id}/retry")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<Void> retryFailedPdf(@PathVariable Long id) {
        documentService.retryFailedPdf(id);
        return ApiResponse.<Void>builder().message("Đã yêu cầu xử lý lại PDF").build();
    }

    @GetMapping("/space/{spaceId}")
    @Operation(summary = "Lấy danh sách tài liệu của một Không gian học tập")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getDocumentsBySpace(@PathVariable("spaceId") Long spaceId) {
        List<Document> docs = documentService.getDocumentsBySpace(spaceId);
        List<DocumentResponse> response = docs.stream().map(this::convertToResponse).toList();
        return ResponseEntity.ok(
                ApiResponse.<List<DocumentResponse>>builder()
                        .message("Lấy danh sách tài liệu thành công")
                        .result(response)
                        .build()
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy chi tiết thông tin một tài liệu")
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocumentById(@PathVariable("id") Long id) {
        Document doc = documentService.getDocumentById(id);
        DocumentResponse response = convertToResponse(doc);
        return ResponseEntity.ok(
                ApiResponse.<DocumentResponse>builder()
                        .message("Lấy thông tin tài liệu thành công")
                        .result(response)
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa một tài liệu khỏi hệ thống")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable("id") Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .message("Xóa tài liệu thành công")
                        .build()
        );
    }

    private DocumentResponse convertToResponse(Document doc) {
        String uploadedByName = doc.getUploadedBy() != null
                ? (doc.getUploadedBy().displayName())
                : null;

        return DocumentResponse.builder()
                .id(doc.getId())
                .name(doc.getName())
                .storageUrl(doc.getStorageUrl())
                .fileSize(doc.getFileSize())
                .contentType(doc.getContentType())
                .spaceId(doc.getSpace().getId())
                .status(doc.getStatus())
                .uploadedById(doc.getUploadedBy() != null ? doc.getUploadedBy().getId() : null)
                .uploadedByName(uploadedByName)
                .createdAt(doc.getCreatedAt())
                .build();
    }
}
