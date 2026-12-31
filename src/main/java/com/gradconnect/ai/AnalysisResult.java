package com.gradconnect.ai;

import java.util.List;

public record AnalysisResult(
        String summary,
        List<String> strengths,
        List<String> weaknesses,
        List<String> missingInformation,
        List<String> suggestions,
        List<String> keywordsToAdd
) { }