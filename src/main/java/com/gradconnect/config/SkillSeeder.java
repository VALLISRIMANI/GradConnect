package com.gradconnect.config;

import com.gradconnect.entity.Skill;
import com.gradconnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Fills the skills master list at startup. Safe to run every time: it only adds missing skills. */
@Component
public class SkillSeeder implements CommandLineRunner {

    private static final List<String> DEFAULT_SKILLS = List.of(
            "Java", "Python", "JavaScript", "TypeScript", "C", "C++", "C#", "Go", "Kotlin", "SQL",
            "HTML", "CSS", "React", "Angular", "Vue.js", "Node.js", "Express.js", "Redux",
            "Tailwind CSS", "Bootstrap", "Spring", "Spring Boot", "Spring MVC", "Spring Security",
            "Spring Data JPA", "Hibernate", "JPA", "JDBC", "Servlets", "REST API", "Microservices",
            "JWT", "Maven", "Gradle", "MySQL", "PostgreSQL", "MongoDB", "Redis", "Oracle",
            "Git", "GitHub", "Docker", "Kubernetes", "AWS", "Azure", "GCP", "Linux", "CI/CD", "Jenkins",
            "JUnit", "Mockito", "Postman", "Swagger", "Selenium",
            "Data Structures", "Algorithms", "OOP", "System Design", "Design Patterns",
            "Multithreading", "Java Collections", "Agile", "Scrum",
            "Django", "Flask", "FastAPI", "Pandas", "NumPy", "Machine Learning",
            "Generative AI", "LLM", "RAG", "Prompt Engineering", "LangChain",
            "Kafka", "RabbitMQ", "Power BI", "Excel");

    private final SkillRepository skillRepository;

    public SkillSeeder(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        Set<String> known = skillRepository.findAll().stream()
                .map(Skill::getNormalizedName)
                .collect(Collectors.toCollection(java.util.HashSet::new));

        // known.add(...) returns false if already present, so existing skills are skipped.
        List<Skill> toSave = DEFAULT_SKILLS.stream()
                .map(Skill::new)
                .filter(s -> known.add(s.getNormalizedName()))
                .toList();

        skillRepository.saveAll(toSave);
    }
}