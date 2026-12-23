package com.kmp.Triply.domain.course.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kmp.Triply.domain.course.WeatherCondition;
import com.kmp.Triply.domain.course.dto.response.CourseResponse;
import com.kmp.Triply.domain.course.entity.Course;
import com.kmp.Triply.domain.course.entity.CourseTag;
import com.kmp.Triply.domain.course.entity.CourseType;
import com.kmp.Triply.domain.course.entity.Difficulty;
import com.kmp.Triply.domain.course.entity.IndoorType;
import com.kmp.Triply.domain.course.repository.CourseRepository;
import com.kmp.Triply.domain.user.entity.CompanionType;
import com.kmp.Triply.domain.user.entity.MoveType;
import com.kmp.Triply.domain.user.entity.StyleType;
import com.kmp.Triply.domain.user.entity.UserTravelProfile;
import com.kmp.Triply.domain.user.repository.UserTravelProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoursePersonalRecommendTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserTravelProfileRepository userTravelProfileRepository;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private CourseService courseService;

    private final Course historyCourse = course("웅진, 왕이 숨긴 하루", IndoorType.MIXED, Set.of(CourseTag.HISTORY, CourseTag.MUSEUM));
    private final Course foodCourse = course("바다가 갈라지는 시간", IndoorType.MIXED, Set.of(CourseTag.FOOD));
    private final Course healingCourse = course("금강 하구의 생태 탐사대", IndoorType.MIXED, Set.of(CourseTag.NATURE));

    @Test
    void 역사를_좋아하면_역사_코스가_먼저_오고_맞춤_점수가_붙는다() {
        when(courseRepository.findActiveCourses(any(), any()))
                .thenReturn(List.of(foodCourse, healingCourse, historyCourse));
        when(userTravelProfileRepository.findByUserId(7L))
                .thenReturn(Optional.of(profile(80, 65, 20, 35, 65)));

        List<CourseResponse> recommended = courseService.recommendCourses("44", WeatherCondition.CLEAR, 7L);

        assertThat(recommended).extracting(CourseResponse::getTitle)
                .containsExactly("웅진, 왕이 숨긴 하루", "금강 하구의 생태 탐사대", "바다가 갈라지는 시간");
        // 역사 80, 감성 65 의 평균
        assertThat(recommended.get(0).getMatchScore()).isEqualTo(73);
    }

    @Test
    void 성향_검사를_안_했으면_날씨로만_정렬하고_맞춤_점수는_없다() {
        when(courseRepository.findActiveCourses(any(), any()))
                .thenReturn(List.of(foodCourse, healingCourse, historyCourse));
        when(userTravelProfileRepository.findByUserId(7L)).thenReturn(Optional.empty());

        List<CourseResponse> recommended = courseService.recommendCourses("44", WeatherCondition.CLEAR, 7L);

        assertThat(recommended).extracting(CourseResponse::getTitle)
                .containsExactly("바다가 갈라지는 시간", "금강 하구의 생태 탐사대", "웅진, 왕이 숨긴 하루");
        assertThat(recommended).extracting(CourseResponse::getMatchScore).containsOnlyNulls();
    }

    @Test
    void 전부_야외인_코스는_모험_점수도_본다() {
        Course outdoor = course("하루 만에 서해 낙조를 훔쳐라", IndoorType.OUTDOOR, Set.of(CourseTag.SUNSET));

        assertThat(CourseService.matchScore(outdoor, profile(0, 90, 0, 50, 0))).isEqualTo(70);
    }

    @Test
    void 성향_축에_닿지_않는_코스는_0점이다() {
        Course plain = course("아이와 걷는 길", IndoorType.MIXED, Set.of(CourseTag.KID_FRIENDLY));

        assertThat(CourseService.matchScore(plain, profile(80, 80, 80, 80, 80))).isZero();
    }

    private static UserTravelProfile profile(int history, int adventure, int food, int healing, int culture) {
        UserTravelProfile profile = UserTravelProfile.builder()
                .styleType(StyleType.HISTORY)
                .moveType(MoveType.WALK)
                .companionType(CompanionType.FRIENDS)
                .build();
        profile.updateScores((short) history, (short) adventure, (short) food, (short) healing, (short) culture);
        return profile;
    }

    private static Course course(String title, IndoorType indoorType, Set<CourseTag> tags) {
        return Course.builder()
                .title(title)
                .description(title)
                .regionCode("44")
                .city("공주")
                .difficulty(Difficulty.NORMAL)
                .estimatedMinutes(300)
                .courseType(CourseType.GENERAL)
                .indoorType(indoorType)
                .tags(tags)
                .isAiGenerated(false)
                .build();
    }
}
