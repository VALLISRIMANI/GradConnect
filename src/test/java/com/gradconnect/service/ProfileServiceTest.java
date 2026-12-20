package com.gradconnect.service;

import com.gradconnect.dto.EducationDto;
import com.gradconnect.dto.ProfileResponse;
import com.gradconnect.entity.Role;
import com.gradconnect.entity.Skill;
import com.gradconnect.entity.User;
import com.gradconnect.entity.UserProfile;
import com.gradconnect.exception.BadRequestException;
import com.gradconnect.repository.SkillRepository;
import com.gradconnect.repository.UserProfileRepository;
import com.gradconnect.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private UserProfileRepository profileRepository;
    @Mock private SkillRepository skillRepository;

    @InjectMocks private ProfileService profileService;

    private final User user = new User("Asha Rao", "asha@example.com", "HASH", Role.USER);

    @Test
    void getProfile_createsEmptyProfileWhenNoneExists() {
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUserId(any())).thenReturn(Optional.empty());
        when(profileRepository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        ProfileResponse response = profileService.getProfile("asha@example.com");

        assertEquals("Asha Rao", response.fullName());
        assertNull(response.headline());
        assertTrue(response.skills().isEmpty());
        verify(profileRepository).save(any(UserProfile.class));
    }

    @Test
    void replaceSkills_reusesExistingCreatesNewAndIgnoresDuplicates() {
        UserProfile profile = new UserProfile(user);
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUserId(any())).thenReturn(Optional.of(profile));
        when(skillRepository.findByNormalizedNameIn(any())).thenReturn(List.of(new Skill("Java")));
        when(skillRepository.save(any(Skill.class))).thenAnswer(inv -> inv.getArgument(0));

        ProfileResponse response = profileService.replaceSkills("asha@example.com",
                List.of("java", "  Spring   Boot ", "JAVA"));

        // "Java" keeps its master-list spelling; the duplicate "JAVA" is dropped.
        assertEquals(List.of("Java", "Spring Boot"), response.skills());
        verify(skillRepository, times(1)).save(any(Skill.class));   // only "Spring Boot" was new
    }

    @Test
    void replaceEducations_endYearBeforeStartYear_throwsBadRequest() {
        EducationDto bad = new EducationDto("ABC College", "B.Tech", "CSE", 2027, 2023, null);

        assertThrows(BadRequestException.class,
                () -> profileService.replaceEducations("asha@example.com", List.of(bad)));

        verifyNoInteractions(profileRepository);   // validation happens before touching the database
    }
}