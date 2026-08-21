package com.example.demo.controller;

import com.example.demo.dto.SummaryRequest;
import com.example.demo.dto.SummaryResponse;
import com.example.demo.service.DocumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(
            DocumentService documentService) {

        this.documentService = documentService;
    }

    @PostMapping(
            value = "/upload",
            consumes = "multipart/form-data")
    public ResponseEntity<SummaryResponse> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(
                    value = "length",
                    defaultValue = "medium")
            String length) throws Exception {

        SummaryResponse response =
                documentService.processDocument(
                        file,
                        length);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/text")
    public ResponseEntity<SummaryResponse> summarizeText(
            @RequestBody SummaryRequest request)
            throws Exception {

        SummaryResponse response =
                documentService.processText(
                        request.getText(),
                        request.getLength());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {

        return ResponseEntity.ok(
                "Document Summary Assistant is running");
    }
}