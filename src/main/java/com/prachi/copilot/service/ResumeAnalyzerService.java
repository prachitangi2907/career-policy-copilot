package com.prachi.copilot.service;

import com.prachi.copilot.model.ResumeAnalysisResult;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeAnalyzerService {

    interface ResumeAssistant {
        @SystemMessage("""
                You are a strict, factual career and resume evaluator.
                Evaluate the resume strictly against the provided policy/job context.
                Do not invent skills, degrees, or experience not present in the resume.
                Return a concise, accurate structured evaluation.
                """)
        ResumeAnalysisResult analyze(
                @V("policyContext") String policyContext,
                @V("resumeText") String resumeText,
                @UserMessage String prompt
        );
    }

    private final ResumeAssistant assistant;

    public ResumeAnalyzerService(ChatLanguageModel chatLanguageModel) {
        this.assistant = AiServices.builder(ResumeAssistant.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
    }

    public ResumeAnalysisResult analyzeResume(String policyContext, String resumeText) {
        String safePolicy = (policyContext == null || policyContext.isBlank())
                ? "General software/engineering role alignment."
                : policyContext;

        String prompt = """
                Policy / Job Context:
                {{policyContext}}

                Resume Content:
                {{resumeText}}

                Provide matchScore (0-100), summary, strengths, missingSkills, and recommendations.
                """;

        return assistant.analyze(safePolicy, resumeText, prompt);
    }

	public Object analyze(MultipartFile any) {
		// TODO Auto-generated method stub
		return null;
	}
}