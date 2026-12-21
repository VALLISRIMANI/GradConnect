package com.gradconnect.repository;

import com.gradconnect.entity.Job;
import com.gradconnect.entity.JobSkill;
import com.gradconnect.entity.JobType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/** Small reusable filter pieces. The service combines only the ones the user actually sent. */
public final class JobSpecifications {

    private static final char ESC = '!';

    private JobSpecifications() { }

    public static Specification<Job> isActive() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    public static Specification<Job> keyword(String text) {
        String pattern = likePattern(text);
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern, ESC),
                cb.like(cb.lower(root.get("company")), pattern, ESC));
    }

    public static Specification<Job> location(String text) {
        String pattern = likePattern(text);
        return (root, query, cb) -> cb.like(cb.lower(root.get("location")), pattern, ESC);
    }

    public static Specification<Job> jobType(JobType type) {
        return (root, query, cb) -> cb.equal(root.get("jobType"), type);
    }

    /** Jobs that list this skill (required or preferred). Uses an EXISTS sub-query. */
    public static Specification<Job> hasSkill(String normalizedSkill) {
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<JobSkill> js = sub.from(JobSkill.class);
            sub.select(js.<Long>get("id"))
               .where(cb.equal(js.get("job"), root),
                      cb.equal(js.get("skill").get("normalizedName"), normalizedSkill));
            return cb.exists(sub);
        };
    }

    // Escape %, _ (SQL wildcards) so a user typing "100%" searches for a literal "%".
    private static String likePattern(String text) {
        String escaped = text.toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }
}