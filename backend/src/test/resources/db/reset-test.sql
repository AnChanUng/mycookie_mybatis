-- 시험 전용. 스프링 컨텍스트가 새로 뜰 때마다 H2 메모리 DB를 비우고 표를 다시 만든다.
-- JPA 때는 ddl-auto: create-drop 이 같은 일을 했다. 없으면 앞선 시험 클래스가 넣은 계정 · 순위 기록이 다음 시험에 남는다
drop all objects;
create domain if not exists blob as bytea;
