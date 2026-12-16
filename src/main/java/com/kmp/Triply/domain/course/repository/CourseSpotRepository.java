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

    /** 코스 스팟의 관광지 이름·주소·시도코드 (연관 관광지 조회용). 엔티티를 들고 외부 API 를 부르지 않게 값만 꺼낸다 */
    @Query("""
            select ts.name as name, ts.address as address, ts.areaCode as areaCode
            from CourseSpot cs join cs.tourismSpot ts
            where cs.course.id = :courseId
            order by cs.sequenceOrder
            """)
    List<CoursePlace> findPlacesOfCourse(@org.springframework.data.repository.query.Param("courseId") Long courseId);

    interface CoursePlace {
        String getName();
        String getAddress();
        String getAreaCode();
    }
}
