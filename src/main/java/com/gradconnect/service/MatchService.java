package com.gradconnect.service;

import com.gradconnect.dto.MatchResult;
import com.gradconnect.entity.JobSkill;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Pure calculation, no database. Easy to test and easy to explain. */
@Service
public class MatchService {

    static final int REQUIRED_WEIGHT = 2;
    static final int PREFERRED_WEIGHT = 1;

    /** @param userSkillKeys the user's skills as NORMALIZED names (e.g. "springboot") */
    public MatchResult calculate(Set<String> userSkillKeys, List<JobSkill> jobSkills) {
        List<String> matchedRequired = new ArrayList<>();
        List<String> missingRequired = new ArrayList<>();
        List<String> matchedPreferred = new ArrayList<>();
        List<String> missingPreferred = new ArrayList<>();

        for (JobSkill js : jobSkills) {
            boolean has = userSkillKeys.contains(js.getSkill().getNormalizedName());
            String name = js.getSkill().getName();
            if (js.isRequired()) {
                (has ? matchedRequired : missingRequired).add(name);
            } else {
                (has ? matchedPreferred : missingPreferred).add(name);
            }
        }

        int total = (matchedRequired.size() + missingRequired.size()) * REQUIRED_WEIGHT
                  + (matchedPreferred.size() + missingPreferred.size()) * PREFERRED_WEIGHT;
        int earned = matchedRequired.size() * REQUIRED_WEIGHT
                   + matchedPreferred.size() * PREFERRED_WEIGHT;
        int score = total == 0 ? 0 : (int) Math.round(100.0 * earned / total);

        for (List<String> list : List.of(matchedRequired, missingRequired, matchedPreferred, missingPreferred)) {
            list.sort(String.CASE_INSENSITIVE_ORDER);
        }
        return new MatchResult(score, matchedRequired, missingRequired, matchedPreferred, missingPreferred);
    }

    public static String readiness(int score) {
        if (score >= 75) return "Strong match";
        if (score >= 50) return "Good potential";
        return "Needs more skills";
    }
}