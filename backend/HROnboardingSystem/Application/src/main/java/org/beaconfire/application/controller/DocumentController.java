package org.beaconfire.application.controller;

import org.beaconfire.application.dto.ApiResponse;
import org.beaconfire.application.dto.DigitalDocumentResult;
import org.beaconfire.application.dto.PersonalDocumentResult;
import org.beaconfire.application.entity.DigitalDocument;
import org.beaconfire.application.service.DocumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Map<String, List<PersonalDocumentResult>>>> upload(
            @RequestParam("files") MultipartFile[] files) {
        List<PersonalDocumentResult> docs = documentService.uploadFiles(files);
        Map<String, List<PersonalDocumentResult>> data = new HashMap<>();
        data.put("PersonalDocument", docs);
        ApiResponse<Map<String, List<PersonalDocumentResult>>> response = new ApiResponse<>("Files uploaded successfully", data);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, List<DigitalDocumentResult>>>> retrieve() {
        List<DigitalDocument> docs = documentService.getAllDigitalDocuments();
        List<DigitalDocumentResult> results = docs.stream()
                .map(doc -> new DigitalDocumentResult(
                        doc.getType(),
                        doc.getIsRequired(),
                        doc.getPath(),
                        doc.getDescription(),
                        doc.getTitle()
                ))
                .collect(Collectors.<DigitalDocumentResult>toList());
        Map<String, List<DigitalDocumentResult>> data = new HashMap<>();
        data.put("DigitalDocument", results);
        ApiResponse<Map<String, List<DigitalDocumentResult>>> response = new ApiResponse<>("Documents retrieved successfully", data);
        return ResponseEntity.ok(response);
    }
}
