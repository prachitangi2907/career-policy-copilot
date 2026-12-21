package com.prachi.copilot.model;

import java.util.List;

public record ResumeAnalysisResult(
        int matchScore,
        String summary,
        List<String> strengths,
        List<String> missingSkills,
        List<String> recommendations
) {
}