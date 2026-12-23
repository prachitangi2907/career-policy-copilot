package com.prachi.copilot.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.prachi.copilot.CopilotApplication;
import com.prachi.copilot.model.ResumeAnalysisResult;
import com.prachi.copilot.service.PdfExtractorService;
import com.prachi.copilot.service.ResumeAnalyzerService;

@WebMvcTest(controllers = ResumeController.class)
@ContextConfiguration(classes = CopilotApplication.class)
@Import(GlobalExceptionHandler.class)
class ResumeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PdfExtractorService pdfExtractorService;

    @MockitoBean
    private ResumeAnalyzerService resumeAnalyzersService;

    @Test
    void shouldReturn200ForValidPdfFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "%PDF-1.4 sample".getBytes()
        );

        when(pdfExtractorService.extractText(any())).thenReturn("Java backend experience");
        when(resumeAnalyzersService.analyzeResume(any(), any())).thenReturn(
                new ResumeAnalysisResult(
                        75,
                        "Summary",
                        List.of("Java"),
                        List.of("Docker"),
                        List.of("Add tests")
                )
        );

        mockMvc.perform(multipart("/api/resume/analyze").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matchScore").value(75));
    }

    @Test
    void shouldReturn400WhenFileIsEmpty() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "resume.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                new byte[0]
        );

        mockMvc.perform(multipart("/api/resume/analyze").file(emptyFile))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(pdfExtractorService, resumeAnalyzersService);
    }

    @Test
    void shouldReturn415WhenFileIsNotPdf() throws Exception {
        MockMultipartFile txtFile = new MockMultipartFile(
                "file",
                "resume.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "plain text".getBytes()
        );

        mockMvc.perform(multipart("/api/resume/analyze").file(txtFile))
                .andExpect(status().isUnsupportedMediaType());

        verifyNoInteractions(pdfExtractorService, resumeAnalyzersService);
    }
}