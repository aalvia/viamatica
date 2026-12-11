package com.viamatica.caja;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.viamatica.caja.domain.model.enums.ResponseCode;

class CajaApplicationTests {

	@Test
	void responseCodesKeepStableIdentifiers() {
		assertEquals("SUC_000", ResponseCode.SUC_000.code());
		assertEquals("Operación exitosa", ResponseCode.SUC_000.message());
		assertEquals("NEG_014", ResponseCode.NEG_014.code());
	}

}
