package com.kmp.Triply.domain.reward.repository;

import com.kmp.Triply.domain.reward.entity.UserCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

    /** 사용자에게 읽어 주는 코드라 헷갈리는 글자(I·O·0·1)는 뺐다. */
    String COUPON_CODE_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    int COUPON_CODE_LENGTH = 8;
    SecureRandom COUPON_CODE_RANDOM = new SecureRandom();

    List<UserCoupon> findByUserIdOrderByIssuedAtDesc(Long userId);

    Optional<UserCoupon> findByCouponIdAndUserIdAndGameRoomId(Long couponId, Long userId, Long gameRoomId);

    boolean existsByCouponCode(String couponCode);

    long countByCouponId(Long couponId);

    /**
     * 발급 한도에 셀 발급 수. 체험(DEMO) 계정이 받은 쿠폰은 심사용 체험이라 한도에 넣지 않는다 —
     * 심사위원이 쿠폰 보상을 볼 수 있으면서 제휴처의 실제 발급 수량은 줄지 않는다.
     */
    @Query("""
            select count(uc) from UserCoupon uc
            where uc.coupon.id = :couponId
              and uc.user.role <> com.kmp.Triply.domain.user.entity.Role.DEMO
            """)
    long countRealIssuesByCouponId(@Param("couponId") Long couponId);

    /** 중복 없는 쿠폰 코드. 유일성 검사가 이 테이블에 있으니 발급 코드 생성도 여기 둔다. */
    default String nextUniqueCouponCode() {
        String couponCode;
        do {
            StringBuilder builder = new StringBuilder("TRIPLY-");
            for (int index = 0; index < COUPON_CODE_LENGTH; index++) {
                builder.append(COUPON_CODE_CHARACTERS.charAt(
                        COUPON_CODE_RANDOM.nextInt(COUPON_CODE_CHARACTERS.length())));
            }
            couponCode = builder.toString();
        } while (existsByCouponCode(couponCode));
        return couponCode;
    }
}
