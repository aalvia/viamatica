-- Rutinas de negocio en PL/pgSQL.
-- fn_generar_codigo_turno inserta el turno y devuelve la fila.
-- sp_cambiar_servicio_contrato sustituye el contrato vigente y abre la renovación.

BEGIN;

CREATE OR REPLACE FUNCTION fn_generar_codigo_turno(p_attentiontypeid BIGINT)
RETURNS turn
LANGUAGE plpgsql
AS $$
DECLARE
    v_prefix CHAR(2);
    v_next   INTEGER;
    v_turn   turn%ROWTYPE;
BEGIN
    -- El bloqueo de la fila del tipo serializa la generación de ese prefijo.
    SELECT prefix
      INTO v_prefix
      FROM attentiontype
     WHERE attentiontypeid = p_attentiontypeid
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'El tipo de atención % no existe', p_attentiontypeid
            USING ERRCODE = 'P0002';
    END IF;

    SELECT COALESCE(MAX(SUBSTRING(description FROM 3 FOR 4)::INTEGER), 0) + 1
      INTO v_next
      FROM turn
     WHERE SUBSTRING(description FROM 1 FOR 2) = v_prefix;

    IF v_next > 9999 THEN
        RAISE EXCEPTION 'Se agotó el correlativo para el prefijo %', v_prefix
            USING ERRCODE = 'P0001';
    END IF;

    INSERT INTO turn (description, date, attentiontype_attentiontypeid)
    VALUES (v_prefix || LPAD(v_next::TEXT, 4, '0'), CURRENT_TIMESTAMP, p_attentiontypeid)
    RETURNING *
      INTO v_turn;

    RETURN v_turn;
END;
$$;

COMMENT ON FUNCTION fn_generar_codigo_turno(BIGINT) IS
    'Genera de forma atómica el código de 2 letras y 4 dígitos, inserta el turno con su tipo de atención y lo retorna. La caja y el gestor se asignan después.';

CREATE OR REPLACE PROCEDURE sp_cambiar_servicio_contrato(
    p_contractid BIGINT,
    p_new_serviceid BIGINT
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_status     VARCHAR(3);
    v_enddate    TIMESTAMPTZ;
    v_client_id  BIGINT;
    v_method_id  BIGINT;
    v_old_speed  INTEGER;
    v_new_speed  INTEGER;
    v_new_active BOOLEAN;
BEGIN
    SELECT c.statuscontract_statusid,
           c.enddate,
           c.client_clientid,
           c.methodpayment_methodpaymentid,
           s.speed_mbps
      INTO v_status, v_enddate, v_client_id, v_method_id, v_old_speed
      FROM contract c
      JOIN service s ON s.serviceid = c.service_serviceid
     WHERE c.contractid = p_contractid
     FOR UPDATE OF c;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'El contrato % no existe', p_contractid
            USING ERRCODE = 'P0002';
    END IF;

    IF v_status <> 'VIG' THEN
        RAISE EXCEPTION 'Solo se puede cambiar el servicio de un contrato vigente (VIG). Estado actual: %', v_status
            USING ERRCODE = 'P0001';
    END IF;

    SELECT speed_mbps, active
      INTO v_new_speed, v_new_active
      FROM service
     WHERE serviceid = p_new_serviceid;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'El servicio % no existe', p_new_serviceid
            USING ERRCODE = 'P0002';
    END IF;

    IF NOT v_new_active THEN
        RAISE EXCEPTION 'El servicio % no está activo', p_new_serviceid
            USING ERRCODE = 'P0001';
    END IF;

    IF v_new_speed = v_old_speed THEN
        RAISE EXCEPTION 'El nuevo servicio debe tener una velocidad mayor o menor a la del contrato vigente'
            USING ERRCODE = 'P0001';
    END IF;

    UPDATE contract
       SET statuscontract_statusid = 'SUS'
     WHERE contractid = p_contractid;

    -- La renovación empieza en el momento del cambio. enddate se copia sin modificar.
    INSERT INTO contract (
        startdate,
        enddate,
        service_serviceid,
        statuscontract_statusid,
        client_clientid,
        methodpayment_methodpaymentid
    ) VALUES (
        CURRENT_TIMESTAMP,
        v_enddate,
        p_new_serviceid,
        'REN',
        v_client_id,
        v_method_id
    );
END;
$$;

COMMENT ON PROCEDURE sp_cambiar_servicio_contrato(BIGINT, BIGINT) IS
    'Pasa el contrato vigente a SUS y crea uno nuevo en REN, con inicio en el momento del cambio y la misma fecha fin.';

COMMIT;
