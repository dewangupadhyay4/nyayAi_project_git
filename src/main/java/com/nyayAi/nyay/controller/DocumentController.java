package com.nyayAi.nyay.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.entity.Document;
import com.nyayAi.nyay.service.DocumentService;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/documents")
@Tag(name = "Documents", description = "Upload and manage case documents")
public class DocumentController {

    @Autowired private DocumentService documentService;

    @PostMapping(value = "/upload/{caseId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a document for a case")
    public ResponseEntity<ApiResponse<Document>> uploadDocument(
            @PathVariable Long caseId,
            @RequestPart("file") MultipartFile file,
            @RequestParam Document.DocumentType documentType,
            @RequestParam(required = false) String description,
            @AuthenticationPrincipal UserDetailsImpl currentUser) throws IOException {
        Document doc = documentService.uploadDocument(caseId, file, documentType, description, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Document uploaded", doc));
    }

    @GetMapping("/case/{caseId}")
    @Operation(summary = "Get all documents for a case")
    public ResponseEntity<ApiResponse<List<Document>>> getCaseDocuments(@PathVariable Long caseId) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getCaseDocuments(caseId)));
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "Download a document")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) throws IOException {
        Document doc = documentService.findById(id);
        Path path = Paths.get(doc.getFilePath());
        Resource resource = new UrlResource(path.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(doc.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getOriginalName() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a document")
    public ResponseEntity<ApiResponse<String>> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.ok(ApiResponse.success("Document deleted", null));
    }
}
