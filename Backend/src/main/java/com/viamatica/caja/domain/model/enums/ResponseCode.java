package com.viamatica.caja.domain.model.enums;

public enum ResponseCode {
	SUC_000("Operación exitosa"),
	SUC_001("Registro creado"),
	SUC_002("Registro actualizado"),
	SUC_003("Registro desactivado"),

	VAL_001("Datos de entrada inválidos"),
	VAL_002("El nombre de usuario no cumple el formato"),
	VAL_003("La contraseña no cumple el formato"),
	VAL_004("La identificación no cumple el formato"),
	VAL_005("El teléfono no cumple el formato"),
	VAL_006("La dirección no cumple el formato"),
	VAL_007("La referencia de la dirección no cumple el formato"),
	VAL_008("El código de turno no cumple el formato"),
	VAL_009("El correo no cumple el formato"),

	AUT_001("Credenciales inválidas"),
	AUT_002("Token ausente o inválido"),
	AUT_003("Token expirado"),
	AUT_004("El usuario no tiene permiso para esta operación"),
	AUT_005("El usuario está pendiente de aprobación"),
	AUT_006("El usuario está bloqueado"),
	AUT_007("El usuario está inactivo"),

	NEG_001("El nombre de usuario ya existe"),
	NEG_002("El cliente ya está registrado"),
	NEG_003("La caja ya tiene el máximo de 2 cajeros asignados"),
	NEG_004("La caja ya tiene una sesión activa"),
	NEG_005("Solo un usuario con rol CAJERO puede asignarse a una caja"),
	NEG_006("Solo se puede operar un contrato vigente"),
	NEG_007("El nuevo servicio debe tener una velocidad distinta"),
	NEG_008("El servicio no existe o no está activo"),
	NEG_009("Registro no encontrado"),
	NEG_010("El cliente no tiene un contrato vigente"),
	NEG_011("El tipo de atención no corresponde al turno"),
	NEG_012("La cuenta asociada al cliente debe tener rol CLIENTE"),
	NEG_013("El usuario ya tiene una sesión activa"),
	NEG_014("La eliminación física no está permitida"),
	NEG_015("El tipo de atención no existe"),
	NEG_016("Se agotó el correlativo del turno"),
	NEG_017("El cliente está inactivo"),
	NEG_018("El turno no está asignado a una caja"),
	NEG_019("El turno ya tiene una atención registrada"),
	NEG_020("La atención pasa de Solicitado a En curso y de En curso a Finalizado"),

	ERR_000("Error interno"),
	ERR_001("Error de persistencia");

	private final String message;

	ResponseCode(String message) {
		this.message = message;
	}

	public String code() {
		return name();
	}

	public String message() {
		return message;
	}
}
