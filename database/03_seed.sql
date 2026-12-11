-- Datos iniciales. Las contraseñas se guardan solo como hash BCrypt ($2b$, costo 10).
-- Usuarios de prueba (usuario / contraseña en claro, únicamente para la prueba):
--   admin123   / Admin1234    ADMINISTRADOR  ACT
--   gestor123  / Gestor1234   GESTOR         ACT  creado y aprobado por admin123
--   cajero123  / Cajero1234   CAJERO         ACT  creado y aprobado por admin123
--   cajero234  / Cajero2345   CAJERO         ACT  creado y aprobado por admin123
--   cliente123 / Cliente1234  CLIENTE        ACT  creado y aprobado por admin123
--   gestor234  / Gestor2345   GESTOR         PEN  creado por gestor123, sin aprobar

BEGIN;

INSERT INTO userstatus (statusid, description) VALUES
    ('ACT', 'Activo'),
    ('INA', 'Inactivo'),
    ('PEN', 'Pendiente de aprobación'),
    ('BLO', 'Bloqueado');

INSERT INTO rol (rolid, rolname) VALUES
    (1, 'ADMINISTRADOR'),
    (2, 'GESTOR'),
    (3, 'CAJERO'),
    (4, 'CLIENTE');

INSERT INTO statuscontract (statusid, description) VALUES
    ('VIG', 'Contrato vigente'),
    ('SUS', 'Contrato sustituido'),
    ('CAN', 'Contrato cancelado'),
    ('REN', 'Renovación de servicio');

INSERT INTO methodpayment (methodpaymentid, description, active) VALUES
    (1, 'Efectivo', TRUE),
    (2, 'Transferencia bancaria', TRUE),
    (3, 'Tarjeta de crédito', TRUE),
    (4, 'Débito automático', TRUE);

INSERT INTO attentiontype (attentiontypeid, prefix, description) VALUES
    (1, 'AC', 'Atención al cliente'),
    (2, 'PS', 'Pago de servicio'),
    (3, 'CS', 'Cambio de servicio'),
    (4, 'CP', 'Cambio de forma de pago'),
    (5, 'CC', 'Cancelación de contrato');

INSERT INTO attentionstatus (statusid, description) VALUES
    ('SOL', 'Solicitado'),
    ('CUR', 'En curso'),
    ('FIN', 'Finalizado');

INSERT INTO service (serviceid, servicename, servicedescription, speed_mbps, price, active) VALUES
    (1, 'Fibra Hogar 50', 'Internet de fibra óptica para uso residencial básico.', 50, 22.50, TRUE),
    (2, 'Fibra Hogar 100', 'Internet de fibra óptica para hogares con varios dispositivos.', 100, 29.90, TRUE),
    (3, 'Fibra Plus 200', 'Internet de fibra óptica para teletrabajo y streaming simultáneo.', 200, 39.90, TRUE),
    (4, 'Fibra Ultra 500', 'Internet de fibra óptica de alta capacidad con equipo Wi-Fi 6.', 500, 59.90, TRUE);

INSERT INTO device (deviceid, devicename, service_serviceid, active) VALUES
    (1, 'Router Wi-Fi AC1200', 1, TRUE),
    (2, 'Router Wi-Fi AC1900', 2, TRUE),
    (3, 'Router Wi-Fi AX1800', 3, TRUE),
    (4, 'Router Wi-Fi 6 AX3000', 4, TRUE),
    (5, 'Decodificador HD', 4, TRUE);

INSERT INTO cash (cashid, cashdescription, active) VALUES
    (1, 'Caja Matriz Centro', TRUE),
    (2, 'Caja Agencia Norte', TRUE);

INSERT INTO "user" (
    userid, username, email, password, rol_rolid, creationdate,
    usercreate, userapproval, dateapproval, userstatus_statusid
) VALUES
    (1, 'admin123', 'admin123@viamatica.test',
        '$2b$10$wvqG5Mk2x138n17pUFmcuuWbWSR0wLC1u5Sewnegq19IoUg.DVo/.',
        1, TIMESTAMPTZ '2026-11-01 08:00:00-05',
        NULL, NULL, NULL, 'ACT'),
    (2, 'gestor123', 'gestor123@viamatica.test',
        '$2b$10$8FIMksH3KyLZwMtRlPR0jOwGxMb7zJ6vRooypRc9UnKOa35tJlxum',
        2, TIMESTAMPTZ '2026-11-02 09:00:00-05',
        1, 1, TIMESTAMPTZ '2026-11-02 09:05:00-05', 'ACT'),
    (3, 'cajero123', 'cajero123@viamatica.test',
        '$2b$10$5Ze8J3m5MGs1qwLfjP5PW.PFsPxNpyFzUdFn8TgedpMcjy0KLdeaq',
        3, TIMESTAMPTZ '2026-11-02 09:10:00-05',
        1, 1, TIMESTAMPTZ '2026-11-02 09:12:00-05', 'ACT'),
    (4, 'cajero234', 'cajero234@viamatica.test',
        '$2b$10$BkUjdI7wOlAif4k9RdMN0ezVXb.Psk346JHcqp8ieAKZBBaDdiFry',
        3, TIMESTAMPTZ '2026-11-03 10:00:00-05',
        1, 1, TIMESTAMPTZ '2026-11-03 10:05:00-05', 'ACT'),
    (5, 'cliente123', 'cliente123@viamatica.test',
        '$2b$10$gELfUXg3cCY0wg9vdoLA3ev6/5Qz7WSIahddez6iuCdAE0v9UPNL2',
        4, TIMESTAMPTZ '2026-11-04 11:30:00-05',
        1, 1, TIMESTAMPTZ '2026-11-04 11:35:00-05', 'ACT'),
    (6, 'gestor234', 'gestor234@viamatica.test',
        '$2b$10$w.yuh5NfpC1sk90nxGW8J.WpcM1AzXRbc2Zie1EMLgwut3Ks.bWsy',
        2, TIMESTAMPTZ '2026-12-09 16:20:00-05',
        2, NULL, NULL, 'PEN');

-- Los dos cajeros quedan en la caja matriz, que es el máximo permitido. La agencia norte queda sin asignación.
INSERT INTO usercash (user_userid, cash_cashid, active, session_active, session_started_at) VALUES
    (3, 1, TRUE, FALSE, NULL),
    (4, 1, TRUE, FALSE, NULL);

INSERT INTO client (
    name, lastname, identification, email, phonenumber, address, referenceaddress, status, user_userid
) VALUES (
    'Cliente', 'Semilla', '1710000123', 'cliente123@viamatica.test', '0991000123',
    'Avenida Amazonas N34-451 y Avenida Nacion Unidas',
    'Edificio Viamatica, planta baja, frente al parque',
    'ACT', 5
);

INSERT INTO menu (menuid, label, route, icon, display_order, active) VALUES
    (1, 'Inicio', '/home', 'home', 1, TRUE),
    (2, 'Dashboard', '/dashboard', 'chart', 2, TRUE),
    (3, 'Usuarios', '/admin/usuarios', 'users', 3, TRUE),
    (4, 'Asignación de turnos', '/gestor/turnos', 'ticket', 4, TRUE),
    (5, 'Procesos de caja', '/cajero/caja', 'cash', 5, TRUE),
    (6, 'Clientes', '/cajero/clientes', 'contact', 6, TRUE);

INSERT INTO rol_menu (rol_rolid, menu_menuid) VALUES
    (1, 1), (1, 2), (1, 3),
    (2, 1), (2, 4),
    (3, 1), (3, 5), (3, 6),
    (4, 1);

SELECT setval(pg_get_serial_sequence('rol', 'rolid'), (SELECT MAX(rolid) FROM rol));
SELECT setval(pg_get_serial_sequence('methodpayment', 'methodpaymentid'), (SELECT MAX(methodpaymentid) FROM methodpayment));
SELECT setval(pg_get_serial_sequence('attentiontype', 'attentiontypeid'), (SELECT MAX(attentiontypeid) FROM attentiontype));
SELECT setval(pg_get_serial_sequence('service', 'serviceid'), (SELECT MAX(serviceid) FROM service));
SELECT setval(pg_get_serial_sequence('device', 'deviceid'), (SELECT MAX(deviceid) FROM device));
SELECT setval(pg_get_serial_sequence('cash', 'cashid'), (SELECT MAX(cashid) FROM cash));
SELECT setval(pg_get_serial_sequence('"user"', 'userid'), (SELECT MAX(userid) FROM "user"));
SELECT setval(pg_get_serial_sequence('menu', 'menuid'), (SELECT MAX(menuid) FROM menu));

COMMIT;
