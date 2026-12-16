package com.kmp.Triply.domain.ranking.repository;

import com.kmp.Triply.domain.ranking.entity.Ranking;
import com.kmp.Triply.domain.ranking.entity.RankingType;
import com.kmp.Triply.domain.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RankingRepository extends JpaRepository<Ranking, Long> {

    void deleteByGameRoomId(Long gameRoomId);

    /**
     * 코스 랭킹. 체험(DEMO) 방의 기록은 GPS 인증 없이 낸 점수라 실제 참가자와 겨루지 않게 뺀다.
     * 체험 방은 방장이 체험 계정인 방이다 (체험 계정은 일반 방에 섞일 수 없다).
     * team·user 는 응답을 만들 때 행마다 읽으므로 같이 가져온다 (N+1 방지).
     */
    @Query("""
            select r from Ranking r
            left join fetch r.team
            left join fetch r.user
            where r.gameRoom.course.id = :courseId
              and r.rankingType = :rankingType
              and r.gameRoom.host.role <> :excludedHostRole
            order by r.finalScore desc, r.rank asc
            """)
    List<Ranking> findCourseRankingsExcludingHostRole(
            @Param("courseId") Long courseId,
            @Param("rankingType") RankingType rankingType,
            @Param("excludedHostRole") Role excludedHostRole
    );
}
