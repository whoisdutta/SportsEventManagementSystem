-- ============================================================
--  SPORTS EVENT MANAGEMENT SYSTEM — plsql_setup.sql
--  Run as: whoisdutta @ XEPDB1
--  Run AFTER project_setup.sql
--  Contains: Functions, Procedures, Triggers
-- ============================================================

-- ─────────────────────────────────────────────
--  STEP 1 : DROP OLD PL/SQL OBJECTS (safe rerun)
-- ─────────────────────────────────────────────
BEGIN EXECUTE IMMEDIATE 'DROP FUNCTION  get_student_event_count';      EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP FUNCTION  get_team_size';                EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP PROCEDURE register_student_event';       EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP PROCEDURE register_team_event';          EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP PROCEDURE add_student_result';           EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP PROCEDURE add_team_result';              EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TRIGGER  trg_validate_indiv_reg';        EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TRIGGER  trg_validate_team_reg';         EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TRIGGER  trg_prevent_dup_student_reg';   EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TRIGGER  trg_prevent_dup_team_reg';      EXCEPTION WHEN OTHERS THEN NULL; END;
/

-- ═════════════════════════════════════════════════════════════
--  FUNCTIONS
-- ═════════════════════════════════════════════════════════════

-- ─────────────────────────────────────────────
--  FUNCTION 1 : get_student_event_count
--  Returns the total number of individual events
--  a student is registered for.
--  Test: SELECT get_student_event_count('S1001') FROM DUAL;
-- ─────────────────────────────────────────────
CREATE OR REPLACE FUNCTION get_student_event_count(
    p_student_id IN VARCHAR2
) RETURN NUMBER IS
    v_count NUMBER;
BEGIN
    SELECT COUNT(*)
    INTO   v_count
    FROM   REGISTRATION
    WHERE  STUDENT_ID = p_student_id;
    RETURN v_count;
EXCEPTION
    WHEN OTHERS THEN RETURN 0;
END;
/

-- ─────────────────────────────────────────────
--  FUNCTION 2 : get_team_size
--  Returns the number of members in a team.
--  Test: SELECT get_team_size('T6001') FROM DUAL;
-- ─────────────────────────────────────────────
CREATE OR REPLACE FUNCTION get_team_size(
    p_team_id IN VARCHAR2
) RETURN NUMBER IS
    v_size NUMBER;
BEGIN
    SELECT COUNT(*)
    INTO   v_size
    FROM   TEAM_MEMBER
    WHERE  TEAM_ID = p_team_id;
    RETURN v_size;
EXCEPTION
    WHEN OTHERS THEN RETURN 0;
END;
/

-- ═════════════════════════════════════════════════════════════
--  PROCEDURES
-- ═════════════════════════════════════════════════════════════

-- ─────────────────────────────────────────────
--  PROCEDURE 1 : register_student_event
--  Registers a student for an INDIVIDUAL event.
--  Auto-generates Registration ID via reg_seq.
--  Called from Java via CallableStatement.
--  JDBC: {call register_student_event(?,?)}
-- ─────────────────────────────────────────────
CREATE OR REPLACE PROCEDURE register_student_event(
    p_student_id IN VARCHAR2,
    p_event_id   IN VARCHAR2
) IS
    v_reg_id     VARCHAR2(10);
    v_event_type VARCHAR2(15);
    v_count      NUMBER;
BEGIN
    -- Validate event type
    BEGIN
        SELECT EVENT_TYPE INTO v_event_type
        FROM   EVENT
        WHERE  EVENT_ID = p_event_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20002, 'Event ' || p_event_id || ' does not exist.');
    END;

    IF v_event_type != 'INDIVIDUAL' THEN
        RAISE_APPLICATION_ERROR(-20001,
            'Event ' || p_event_id || ' is a TEAM event. Use team registration.');
    END IF;

    -- Check student exists
    SELECT COUNT(*) INTO v_count FROM STUDENT WHERE STUDENT_ID = p_student_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Student ' || p_student_id || ' does not exist.');
    END IF;

    -- Check duplicate
    SELECT COUNT(*) INTO v_count FROM REGISTRATION
    WHERE STUDENT_ID = p_student_id AND EVENT_ID = p_event_id;
    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20004,
            'Student ' || p_student_id || ' is already registered for event ' || p_event_id || '.');
    END IF;

    -- Generate ID and insert
    SELECT 'R' || TO_CHAR(reg_seq.NEXTVAL) INTO v_reg_id FROM DUAL;

    INSERT INTO REGISTRATION (REGISTRATION_ID, STUDENT_ID, EVENT_ID, REGISTRATION_DATE)
    VALUES (v_reg_id, p_student_id, p_event_id, SYSDATE);

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Student ' || p_student_id ||
                         ' registered for event ' || p_event_id ||
                         '. Registration ID: ' || v_reg_id);
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/

-- ─────────────────────────────────────────────
--  PROCEDURE 2 : register_team_event
--  Registers a team for a TEAM event.
--  Auto-generates Team Registration ID via team_reg_seq.
--  JDBC: {call register_team_event(?,?)}
-- ─────────────────────────────────────────────
CREATE OR REPLACE PROCEDURE register_team_event(
    p_team_id  IN VARCHAR2,
    p_event_id IN VARCHAR2
) IS
    v_team_reg_id VARCHAR2(10);
    v_event_type  VARCHAR2(15);
    v_team_name   VARCHAR2(100);
    v_count       NUMBER;
BEGIN
    -- Validate event type
    BEGIN
        SELECT EVENT_TYPE INTO v_event_type
        FROM   EVENT
        WHERE  EVENT_ID = p_event_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20005, 'Event ' || p_event_id || ' does not exist.');
    END;

    IF v_event_type != 'TEAM' THEN
        RAISE_APPLICATION_ERROR(-20006,
            'Event ' || p_event_id || ' is an INDIVIDUAL event. Use individual registration.');
    END IF;

    -- Validate team exists
    BEGIN
        SELECT TEAM_NAME INTO v_team_name
        FROM   TEAM
        WHERE  TEAM_ID = p_team_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20007, 'Team ' || p_team_id || ' does not exist.');
    END;

    -- Check duplicate
    SELECT COUNT(*) INTO v_count FROM TEAM_REGISTRATION
    WHERE TEAM_ID = p_team_id AND EVENT_ID = p_event_id;
    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20008,
            'Team ' || v_team_name || ' is already registered for event ' || p_event_id || '.');
    END IF;

    -- Generate ID and insert
    SELECT 'TR' || TO_CHAR(team_reg_seq.NEXTVAL) INTO v_team_reg_id FROM DUAL;

    INSERT INTO TEAM_REGISTRATION (TEAM_REG_ID, TEAM_ID, EVENT_ID, REGISTRATION_DATE)
    VALUES (v_team_reg_id, p_team_id, p_event_id, SYSDATE);

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Team ' || v_team_name ||
                         ' registered for event ' || p_event_id ||
                         '. Team Registration ID: ' || v_team_reg_id);
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/

-- ─────────────────────────────────────────────
--  PROCEDURE 3 : add_student_result
--  Inserts a WIN/LOSS result for a student-event pair.
--  JDBC: {call add_student_result(?,?,?)}
-- ─────────────────────────────────────────────
CREATE OR REPLACE PROCEDURE add_student_result(
    p_student_id IN VARCHAR2,
    p_event_id   IN VARCHAR2,
    p_result     IN VARCHAR2
) IS
    v_result_id    VARCHAR2(10);
    v_result_upper VARCHAR2(10);
    v_count        NUMBER;
BEGIN
    v_result_upper := UPPER(TRIM(p_result));

    IF v_result_upper NOT IN ('WIN', 'LOSS') THEN
        RAISE_APPLICATION_ERROR(-20009,
            'Result must be WIN or LOSS. Received: ' || p_result);
    END IF;

    -- Validate registration exists
    SELECT COUNT(*) INTO v_count FROM REGISTRATION
    WHERE STUDENT_ID = p_student_id AND EVENT_ID = p_event_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20010,
            'Student ' || p_student_id || ' is not registered for event ' || p_event_id || '.');
    END IF;

    -- Check duplicate result
    SELECT COUNT(*) INTO v_count FROM INDIVIDUAL_RESULT
    WHERE STUDENT_ID = p_student_id AND EVENT_ID = p_event_id;
    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20011,
            'Result already recorded for student ' || p_student_id ||
            ' in event ' || p_event_id || '.');
    END IF;

    SELECT 'IR' || TO_CHAR(ind_result_seq.NEXTVAL) INTO v_result_id FROM DUAL;

    INSERT INTO INDIVIDUAL_RESULT (RESULT_ID, STUDENT_ID, EVENT_ID, RESULT)
    VALUES (v_result_id, p_student_id, p_event_id, v_result_upper);

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Result ' || v_result_upper ||
                         ' recorded for student ' || p_student_id ||
                         '. Result ID: ' || v_result_id);
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/

-- ─────────────────────────────────────────────
--  PROCEDURE 4 : add_team_result
--  Inserts a WIN/LOSS result for a team-event pair.
--  JDBC: {call add_team_result(?,?,?)}
-- ─────────────────────────────────────────────
CREATE OR REPLACE PROCEDURE add_team_result(
    p_team_id  IN VARCHAR2,
    p_event_id IN VARCHAR2,
    p_result   IN VARCHAR2
) IS
    v_result_id    VARCHAR2(10);
    v_result_upper VARCHAR2(10);
    v_count        NUMBER;
BEGIN
    v_result_upper := UPPER(TRIM(p_result));

    IF v_result_upper NOT IN ('WIN', 'LOSS') THEN
        RAISE_APPLICATION_ERROR(-20012,
            'Result must be WIN or LOSS. Received: ' || p_result);
    END IF;

    -- Validate team registration exists
    SELECT COUNT(*) INTO v_count FROM TEAM_REGISTRATION
    WHERE TEAM_ID = p_team_id AND EVENT_ID = p_event_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20013,
            'Team ' || p_team_id || ' is not registered for event ' || p_event_id || '.');
    END IF;

    -- Check duplicate
    SELECT COUNT(*) INTO v_count FROM TEAM_RESULT
    WHERE TEAM_ID = p_team_id AND EVENT_ID = p_event_id;
    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20014,
            'Result already recorded for team ' || p_team_id ||
            ' in event ' || p_event_id || '.');
    END IF;

    SELECT 'TR' || TO_CHAR(team_result_seq.NEXTVAL) INTO v_result_id FROM DUAL;

    INSERT INTO TEAM_RESULT (RESULT_ID, TEAM_ID, EVENT_ID, RESULT)
    VALUES (v_result_id, p_team_id, p_event_id, v_result_upper);

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Result ' || v_result_upper ||
                         ' recorded for team ' || p_team_id ||
                         '. Result ID: ' || v_result_id);
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/

-- ═════════════════════════════════════════════════════════════
--  TRIGGERS
-- ═════════════════════════════════════════════════════════════

-- ─────────────────────────────────────────────
--  TRIGGER 1 : trg_validate_indiv_reg
--  Prevents inserting a TEAM-type event into the
--  individual REGISTRATION table.
--  Guards DB-level integrity even if app bypassed.
-- ─────────────────────────────────────────────
CREATE OR REPLACE TRIGGER trg_validate_indiv_reg
BEFORE INSERT ON REGISTRATION
FOR EACH ROW
DECLARE
    v_event_type VARCHAR2(15);
BEGIN
    SELECT EVENT_TYPE INTO v_event_type
    FROM   EVENT
    WHERE  EVENT_ID = :NEW.EVENT_ID;

    IF v_event_type = 'TEAM' THEN
        RAISE_APPLICATION_ERROR(-20020,
            'Cannot register student for a TEAM event via individual registration.');
    END IF;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20021,
            'Event ' || :NEW.EVENT_ID || ' does not exist.');
END;
/

-- ─────────────────────────────────────────────
--  TRIGGER 2 : trg_validate_team_reg
--  Prevents inserting an INDIVIDUAL-type event into
--  the TEAM_REGISTRATION table.
-- ─────────────────────────────────────────────
CREATE OR REPLACE TRIGGER trg_validate_team_reg
BEFORE INSERT ON TEAM_REGISTRATION
FOR EACH ROW
DECLARE
    v_event_type VARCHAR2(15);
BEGIN
    SELECT EVENT_TYPE INTO v_event_type
    FROM   EVENT
    WHERE  EVENT_ID = :NEW.EVENT_ID;

    IF v_event_type = 'INDIVIDUAL' THEN
        RAISE_APPLICATION_ERROR(-20022,
            'Cannot register a team for an INDIVIDUAL event via team registration.');
    END IF;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20023,
            'Event ' || :NEW.EVENT_ID || ' does not exist.');
END;
/

-- ═════════════════════════════════════════════════════════════
--  VERIFICATION
-- ═════════════════════════════════════════════════════════════
SELECT OBJECT_NAME, OBJECT_TYPE, STATUS
FROM   USER_OBJECTS
WHERE  OBJECT_TYPE IN ('FUNCTION','PROCEDURE','TRIGGER')
ORDER  BY OBJECT_TYPE, OBJECT_NAME;

-- Quick function tests
SET SERVEROUTPUT ON;
SELECT 'Student S1001 event count: ' || get_student_event_count('S1001') AS TEST FROM DUAL;
SELECT 'Team T6001 size: '           || get_team_size('T6001')            AS TEST FROM DUAL;

PROMPT PL/SQL setup complete.
