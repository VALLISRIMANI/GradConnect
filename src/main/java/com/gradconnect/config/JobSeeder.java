package com.gradconnect.config;

import com.gradconnect.entity.Job;
import com.gradconnect.entity.JobType;
import com.gradconnect.entity.Skill;
import com.gradconnect.repository.JobRepository;
import com.gradconnect.service.SkillService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adds 6 FICTIONAL sample jobs when app.seed-sample-jobs=true and the jobs table is empty.
 * Turn it off in production.
 */
@Component
@ConditionalOnProperty(name = "app.seed-sample-jobs", havingValue = "true")
public class JobSeeder implements CommandLineRunner {

    private final JobRepository jobRepository;
    private final SkillService skillService;

    public JobSeeder(JobRepository jobRepository, SkillService skillService) {
        this.jobRepository = jobRepository;
        this.skillService = skillService;
    }

    @Override
    public void run(String... args) {
        if (jobRepository.count() > 0) return;

        add("Junior Java Backend Developer", "Acme Tech", "Hyderabad", JobType.FULL_TIME, 0,
                "Build and maintain REST APIs for our order platform using Spring Boot and MySQL.",
                "B.Tech/B.E. in CSE or related, 2025-2027 batch.",
                List.of("Java", "Spring Boot", "MySQL", "REST API"), List.of("Docker", "JUnit", "Git"));

        add("Full Stack Developer (React + Spring Boot)", "Nimbus Labs", "Bengaluru", JobType.FULL_TIME, 0,
                "Work across the stack: React dashboards and Spring Boot services.",
                "Any engineering degree. Projects required.",
                List.of("React", "JavaScript", "Java", "Spring Boot", "REST API"), List.of("Git", "MySQL"));

        add("Software Engineering Intern", "Orbit Systems", "Remote", JobType.INTERNSHIP, 0,
                "6-month internship working on internal tools with a mentor.",
                "Pre-final or final-year students.",
                List.of("Java", "Data Structures", "Algorithms"), List.of("Git", "SQL"));

        add("Python Backend Developer", "DataBridge", "Pune", JobType.FULL_TIME, 1,
                "Design APIs and data pipelines using Python and PostgreSQL.",
                "0-2 years of experience.",
                List.of("Python", "FastAPI", "SQL", "REST API"), List.of("Docker", "PostgreSQL", "Git"));

        add("AI Application Developer (Fresher)", "Lumen AI", "Hyderabad", JobType.FULL_TIME, 0,
                "Build LLM-powered features: prompt design, API integration and evaluation.",
                "Strong Python and an AI/LLM project in your portfolio.",
                List.of("Python", "LLM", "REST API", "Prompt Engineering"),
                List.of("RAG", "FastAPI", "LangChain", "Spring Boot"));

        add("DevOps Trainee", "CloudNest", "Chennai", JobType.INTERNSHIP, 0,
                "Learn CI/CD, containers and cloud deployment on real projects.",
                "Final-year students with Linux basics.",
                List.of("Linux", "Git", "Docker"), List.of("AWS", "Jenkins", "CI/CD", "Kubernetes"));
    }

    private void add(String title, String company, String location, JobType type, int exp,
                     String description, String eligibility,
                     List<String> required, List<String> preferred) {
        Job job = new Job(title, company, location, type, exp, description, eligibility, null);
        Map<Skill, Boolean> wanted = new LinkedHashMap<>();
        skillService.findOrCreate(preferred).forEach(s -> wanted.put(s, false));
        skillService.findOrCreate(required).forEach(s -> wanted.put(s, true));
        job.replaceSkills(wanted);
        jobRepository.save(job);
    }
}