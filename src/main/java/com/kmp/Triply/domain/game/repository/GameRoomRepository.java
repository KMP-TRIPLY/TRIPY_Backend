package com.kmp.Triply.domain.game.repository;

import com.kmp.Triply.domain.game.entity.GameRoom;
import com.kmp.Triply.domain.game.entity.GameStatus;
import com.kmp.Triply.domain.user.entity.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface GameRoomRepository extends JpaRepository<GameRoom, Long> {

    boolean existsByRoomCode(String roomCode);

    /**
     * 방 목록 한 줄에 필요한 것: 방 자체 + 방 이름(팀 이름) + 지금 인원.
     * 방마다 따로 세면 목록 길이만큼 쿼리가 늘어나므로 한 번에 가져온다.
     * 체험 계정은 체험 방끼리만 섞인다(GameRoomService.validateSameAccountKind). 들어갈 수 없는 방이 보이지 않게,
     * 보는 사람이 체험 계정이면 체험 방만, 아니면 일반 방만 준다. 체험 방 = 방장이 체험 계정인 방.
     */
    @Query("""
            select room, team.teamName, count(member.id)
            from GameRoom room
            join room.host host
            join Team team on team.gameRoom = room
            left join TeamMember member on member.team = team and member.isActive = true
            where room.status = :status
              and host.role in :hostRoles
            group by room, team.teamName
            order by room.createdAt desc
            """)
    List<Object[]> findRoomSummariesByStatus(@Param("status") GameStatus status,
                                             @Param("hostRoles") Collection<Role> hostRoles);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select room
            from GameRoom room
            where room.status = com.kmp.Triply.domain.game.entity.GameStatus.WAITING
              and room.readySinceAt is not null
              and room.readySinceAt <= :cutoff
            """)
    List<GameRoom> findHostDelegationCandidates(@Param("cutoff") LocalDateTime cutoff);

    /** 만들어 놓고 아무도 시작하지 않은 채 오래 방치된 대기실. */
    @Query("""
            select room
            from GameRoom room
            where room.status = com.kmp.Triply.domain.game.entity.GameStatus.WAITING
              and room.createdAt <= :cutoff
            """)
    List<GameRoom> findStaleWaitingRooms(@Param("cutoff") LocalDateTime cutoff);

    /** 시작해 놓고 끝내지 않은 채 남아 있는 방. 코스가 모두 당일치기라 하루를 넘기면 방치로 본다. */
    @Query("""
            select room
            from GameRoom room
            where room.status = com.kmp.Triply.domain.game.entity.GameStatus.RUNNING
              and room.startedAt is not null
              and room.startedAt <= :cutoff
            """)
    List<GameRoom> findStaleRunningRooms(@Param("cutoff") LocalDateTime cutoff);
}
