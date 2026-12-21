package com.prachi.copilot.controller;

import com.prachi.copilot.model.ResumeAnalysisResult;
import com.prachi.copilot.service.PdfExtractorService;
import com.prachi.copilot.service.ResumeAnalyzerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final PdfExtractorService pdfExtractorService;
    private final ResumeAnalyzerService resumeAnalyzerService;

    public ResumeController(PdfExtractorService pdfExtractorService,
                            ResumeAnalyzerService resumeAnalyzerService) {
        this.pdfExtractorService = pdfExtractorService;
        this.resumeAnalyzerService = resumeAnalyzerService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeAnalysisResult> analyze(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "policyContext", required = false) String policyContext) {

        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is empty");
        }

        String filename = file.getOriginalFilename();
        String contentType = file.getContentType();

        boolean isPdfName = filename != null && filename.toLowerCase().endsWith(".pdf");
        boolean isPdfType = MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(contentType);

        if (!isPdfName || !isPdfType) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Only PDF files are supported"
            );
        }

        String resumeText = pdfExtractorService.extractText(file);
        ResumeAnalysisResult result = resumeAnalyzerService.analyzeResume(policyContext, resumeText);
        return ResponseEntity.ok(result);
    }
}