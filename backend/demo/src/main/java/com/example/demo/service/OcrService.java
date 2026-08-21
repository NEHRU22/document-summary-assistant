package com.example.demo.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class OcrService {

    private static final String TESSERACT_PATH =
            "C:\\Program Files\\Tesseract-OCR\\tesseract.exe";

    public String extractText(MultipartFile file) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is empty");
        }

        String extension = getExtension(file.getOriginalFilename());

        File inputFile = File.createTempFile("document-", extension);

        try {
            file.transferTo(inputFile);

            Path outputBase = Files.createTempFile("ocr-", "");
            Files.deleteIfExists(outputBase);

            ProcessBuilder builder = new ProcessBuilder(
                    TESSERACT_PATH,
                    inputFile.getAbsolutePath(),
                    outputBase.toString(),
                    "-l",
                    "eng"
            );

            builder.redirectErrorStream(true);

            Process process = builder.start();

            StringBuilder output = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            process.getInputStream(),
                            StandardCharsets.UTF_8))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            Path textFile = Path.of(outputBase + ".txt");

            if (exitCode != 0) {
                throw new RuntimeException(
                        "OCR failed: " + output
                );
            }

            if (!Files.exists(textFile)) {
                throw new RuntimeException(
                        "Tesseract did not create OCR output."
                );
            }

            String text = Files.readString(
                    textFile,
                    StandardCharsets.UTF_8
            );

            Files.deleteIfExists(textFile);

            if (text.trim().isEmpty()) {
                throw new RuntimeException(
                        "No readable text found in the image."
                );
            }

            return text.trim();

        } finally {

            if (inputFile.exists()) {
                inputFile.delete();
            }
        }
    }

    private String getExtension(String filename) {

        if (filename == null || !filename.contains(".")) {
            return ".png";
        }

        return filename.substring(
                filename.lastIndexOf(".")
        );
    }
}