-- 심사위원·체험 모드 마이그레이션 (PostgreSQL)
-- Role.DEMO, SocialProvider.DEMO 가 추가됐다. 두 컬럼은 enum 문자열로 저장되고 Hibernate 가
-- CHECK (role IN ('USER','ADMIN')) 같은 제약을 만들어 두었다. ddl-auto: update 는 이 제약을
-- 고치지 않으므로, 그대로 배포하면 체험 계정 저장이 users_role_check 위반으로 실패한다.
-- 배포 전에(또는 TRIPLY_DEMO_ENABLED=true 로 켜기 전에) 직접 실행할 것. 기존 행은 바뀌지 않는다.

BEGIN;

ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check;
ALTER TABLE users ADD CONSTRAINT users_role_check
  CHECK (role IN ('USER', 'ADMIN', 'DEMO'));

ALTER TABLE users DROP CONSTRAINT IF EXISTS users_social_provider_check;
ALTER TABLE users ADD CONSTRAINT users_social_provider_check
  CHECK (social_provider IN ('KAKAO', 'NAVER', 'GOOGLE', 'DEMO'));

COMMIT;

-- 확인용: 두 제약이 새 값으로 바뀌었는지
--   SELECT conname, pg_get_constraintdef(oid) FROM pg_constraint
--   WHERE conrelid = 'users'::regclass AND contype = 'c';
