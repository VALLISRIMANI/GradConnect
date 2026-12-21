package com.gradconnect.dto;

import java.util.List;

public record MatchResult(
        int score,
        List<String> matchedRequired,
        List<String> missingRequired,
        List<String> matchedPreferred,
        List<String> missingPreferred
) { }