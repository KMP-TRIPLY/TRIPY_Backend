-- 사진 미션을 사람 없이 찍는 미션으로 바꾼다 (심사위원 예시 사진·일반 사용자 모두 사람 없이 인증 가능).
-- 실행: 파일을 서버 /tmp 에 올린 뒤 `sudo -u postgres psql -d triply` 로 들어가 `\i /tmp/migration-photo-missions-no-people.sql`
-- 트랜잭션을 열어 둔 채 끝난다. 마지막 확인 결과를 보고 직접 COMMIT; (이상하면 ROLLBACK;) 을 입력한다.

BEGIN;

UPDATE missions SET question = '진남문 현판이 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '진남문 현판이 보이도록 팀 전원 인증샷';
UPDATE missions SET question = '마애삼존상의 미소가 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '삼존상의 미소를 따라 하는 표정으로 팀 전원 인증샷';
UPDATE missions SET question = '간월암과 바닷길이 함께 나오도록 찍기' WHERE mission_type = 'PHOTO' AND question = '간월암과 바닷길이 함께 나오도록 팀 전원 인증샷';
UPDATE missions SET question = '할미·할아비바위와 노을이 함께 나오도록 찍기 — 원정 완료!' WHERE mission_type = 'PHOTO' AND question = '할미·할아비바위를 배경으로 노을 실루엣 단체샷 — 원정 완료!';
UPDATE missions SET question = '대웅전과 앞 계단이 함께 나오도록 찍기' WHERE mission_type = 'PHOTO' AND question = '대웅전 앞 계단에서 팀 전원 인증샷';
UPDATE missions SET question = '출렁다리 한가운데에서 호수가 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '출렁다리 한가운데에서 점프샷';
UPDATE missions SET question = '팀이 함께 먹은 메뉴 찍기 — 보물 획득!' WHERE mission_type = 'PHOTO' AND question = '팀이 함께 먹은 메뉴와 인증샷 — 보물 획득!';
UPDATE missions SET question = '성곽 위에서 천수만이 보이는 방향으로 찍기' WHERE mission_type = 'PHOTO' AND question = '성곽 위에서 천수만이 보이는 방향으로 팀 전원 인증샷';
UPDATE missions SET question = '머드광장 조형물이 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '머드광장 조형물 앞에서 팀 전원 인증샷';
UPDATE missions SET question = '바닷길(또는 석대도) 방향의 바다 찍기 — 임무 완료!' WHERE mission_type = 'PHOTO' AND question = '바닷길(또는 석대도) 방향을 배경으로 단체샷 — 임무 완료!';
UPDATE missions SET question = '겨레의 집 전경 찍기' WHERE mission_type = 'PHOTO' AND question = '겨레의 집을 배경으로 팀 전원 인증샷';
UPDATE missions SET question = '본전 건물이 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '본전 앞에서 팀 전원 인증샷';
UPDATE missions SET question = '돌담길 풍경 찍기 — 기억 복원 완료!' WHERE mission_type = 'PHOTO' AND question = '돌담길에서 팀 전원 인증샷 — 기억 복원 완료!';
UPDATE missions SET question = '성벽 위에서 금강이 보이는 방향으로 찍기' WHERE mission_type = 'PHOTO' AND question = '성벽 위에서 금강이 보이는 방향으로 팀 전원 인증샷';
UPDATE missions SET question = '왕릉원 능선 찍기' WHERE mission_type = 'PHOTO' AND question = '왕릉원 능선을 배경으로 팀 전원 인증샷';
UPDATE missions SET question = '대웅보전 현판이 보이도록 찍기 — 왕의 하루 완료!' WHERE mission_type = 'PHOTO' AND question = '대웅보전 현판 앞에서 팀 전원 인증샷 — 왕의 하루 완료!';
UPDATE missions SET question = '낙화암 백화정에서 백마강이 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '낙화암 백화정에서 백마강을 배경으로 팀 전원 인증샷';
UPDATE missions SET question = '능사 5층 목탑이 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '능사 5층 목탑 앞에서 팀 전원 인증샷';
UPDATE missions SET question = '포룡정 다리 위에서 연못 풍경 찍기 — 사비의 하루 완료!' WHERE mission_type = 'PHOTO' AND question = '포룡정 다리 위에서 연못을 배경으로 단체샷 — 사비의 하루 완료!';
UPDATE missions SET question = '에코리움 온실 안 식물 찍기' WHERE mission_type = 'PHOTO' AND question = '에코리움 온실 안에서 팀 전원 인증샷';
UPDATE missions SET question = '전망대에서 서해 풍경 찍기 — 탐사 완료!' WHERE mission_type = 'PHOTO' AND question = '전망대에서 서해를 배경으로 단체샷 — 탐사 완료!';
UPDATE missions SET question = '향로 전시실이 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '향로 전시실 앞에서 팀 전원 인증샷';
UPDATE missions SET question = '전시관 안 정림사 복원 모형 찍기' WHERE mission_type = 'PHOTO' AND question = '전시관 안 정림사 복원 모형 앞에서 팀 전원 인증샷';
UPDATE missions SET question = '전시관 안 전시물 찍기 — 비 오는 날의 사비 완주!' WHERE mission_type = 'PHOTO' AND question = '전시관 안에서 팀 전원 인증샷 — 비 오는 날의 사비 완주!';
UPDATE missions SET question = '열대관 안 식물 찍기' WHERE mission_type = 'PHOTO' AND question = '열대관 안에서 팀 전원 인증샷';
UPDATE missions SET question = '전시관 안 표본 찍기 — 표본실 탐사 완료!' WHERE mission_type = 'PHOTO' AND question = '전시관 안 표본 앞에서 팀 전원 인증샷 — 표본실 탐사 완료!';
UPDATE missions SET question = '전시관 내부 찍기' WHERE mission_type = 'PHOTO' AND question = '전시관 내부에서 팀 전원 인증샷';
UPDATE missions SET question = '전시실 안 민속품 찍기 — 실내 탐사 완료!' WHERE mission_type = 'PHOTO' AND question = '전시실 안 민속품 앞에서 팀 전원 인증샷 — 실내 탐사 완료!';
UPDATE missions SET question = '대웅보전 현판이 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '대웅보전 현판 앞에서 팀 전원 인증샷';
UPDATE missions SET question = '포룡정 다리 위에서 연꽃 찍기 — 인장을 찾았다!' WHERE mission_type = 'PHOTO' AND question = '포룡정 다리 위에서 연꽃 배경으로 팀 전원 인증샷 — 인장을 찾았다!';
UPDATE missions SET question = '공산성 성문 찍기' WHERE mission_type = 'PHOTO' AND question = '공산성 성문 앞에서 원혼을 달래는 듯한 포즈로 팀 인증샷';
UPDATE missions SET question = '마곡사 연못 찍기' WHERE mission_type = 'PHOTO' AND question = '마곡사 연못 앞에서 원혼에게 묵념하는 포즈로 팀 인증샷';
UPDATE missions SET question = '궁남지 포룡정 찍기' WHERE mission_type = 'PHOTO' AND question = '궁남지 포룡정에서 원혼을 해방시키는 듯한 포즈로 팀 인증샷';
UPDATE missions SET question = '성벽 위에서 성 밖 풍경 찍기' WHERE mission_type = 'PHOTO' AND question = '성벽 위에서 망을 보는 척 팀 전원 작전 포즈 인증샷';
UPDATE missions SET question = '마곡사 일주문 찍기' WHERE mission_type = 'PHOTO' AND question = '마곡사 일주문 앞에서 부흥군 입성 포즈로 팀 인증샷';
UPDATE missions SET question = '석탑 전체가 보이도록 찍기' WHERE mission_type = 'PHOTO' AND question = '석탑 앞에서 부흥군의 결의를 다지는 포즈로 팀 인증샷';
UPDATE missions SET question = '포룡정 찍기 — 작전 완수!' WHERE mission_type = 'PHOTO' AND question = '포룡정 앞에서 작전 완수 승리 포즈로 팀 전원 인증샷';

-- 바뀐 뒤 남은 사진 미션 문구 확인: 사람·팀·포즈·단체·점프가 들어간 줄이 없어야 한다.
SELECT id, question FROM missions WHERE mission_type = 'PHOTO' AND (question LIKE '%인증샷%' OR question LIKE '%단체%' OR question LIKE '%포즈%' OR question LIKE '%점프%' OR question LIKE '%팀 전원%');
SELECT count(*) AS photo_missions FROM missions WHERE mission_type = 'PHOTO';

-- 위 첫 번째 SELECT 가 0 rows 이면: COMMIT;   아니면: ROLLBACK;
