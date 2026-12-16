package com.kmp.Triply.domain.course.repository;

import com.kmp.Triply.domain.course.entity.CourseSpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CourseSpotRepository extends JpaRepository<CourseSpot, Long> {

    List<CourseSpot> findAllByCourseIdOrderBySequenceOrderAsc(Long courseId);

    long countByCourseId(Long courseId);

    /** 코스에 쓰이는데 대표 사진이 아직 없는 관광지의 콘텐츠 ID (서버 시작 때 관광공사에서 채운다) */
    @Query("""
            select distinct ts.openApiContentId from CourseSpot cs join cs.tourismSpot ts
            where ts.thumbnailUrl is null or ts.thumbnailUrl = ''
            """)
    List<String> findContentIdsWithoutThumbnail();
}
