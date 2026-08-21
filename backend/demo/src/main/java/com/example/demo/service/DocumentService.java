package com.example.demo.service;

import com.example.demo.dto.SummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {

    private final PdfService pdfService;
    private final OcrService ocrService;
    private final AiSummaryService aiSummaryService;

    public DocumentService(
            PdfService pdfService,
            OcrService ocrService,
            AiSummaryService aiSummaryService) {

        this.pdfService = pdfService;
        this.ocrService = ocrService;
        this.aiSummaryService = aiSummaryService;
    }

    public SummaryResponse processDocument(
            MultipartFile file,
            String length) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a document");
        }

        String fileName =
                file.getOriginalFilename();

        if (fileName == null) {
            throw new IllegalArgumentException(
                    "Invalid file name");
        }

        String lowerName =
                fileName.toLowerCase();

        String extractedText;

        if (lowerName.endsWith(".pdf")) {

            extractedText =
                    pdfService.extractText(file);

        } else if (
                lowerName.endsWith(".png")
                        || lowerName.endsWith(".jpg")
                        || lowerName.endsWith(".jpeg")
                        || lowerName.endsWith(".bmp")
                        || lowerName.endsWith(".tiff")) {

            extractedText =
                    ocrService.extractText(file);

        } else {

            throw new IllegalArgumentException(
                    "Unsupported file type. "
                            + "Please upload PDF, PNG, JPG, JPEG, BMP or TIFF.");
        }

        if (extractedText == null
                || extractedText.isBlank()) {

            throw new IllegalArgumentException(
                    "Could not extract any text from the document");
        }

        AiSummaryService.SummaryResult result =
                aiSummaryService.generateSummary(
                        extractedText,
                        length);

        return new SummaryResponse(
                result.summary(),
                result.keyPoints(),
                result.suggestions(),
                extractedText);
    }

    public SummaryResponse processText(
            String text,
            String length) throws Exception {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter some text");
        }

        AiSummaryService.SummaryResult result =
                aiSummaryService.generateSummary(
                        text,
                        length);

        return new SummaryResponse(
                result.summary(),
                result.keyPoints(),
                result.suggestions(),
                text);
    }
}