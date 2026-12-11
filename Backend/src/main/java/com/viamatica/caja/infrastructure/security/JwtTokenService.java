package com.viamatica.caja.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenService {

	static final String PURPOSE_ACCESS = "access";
	static final String PURPOSE_RESET = "reset";

	private final SecretKey key;
	private final long accessMinutes;
	private final long resetMinutes;

	public JwtTokenService(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.access-minutes}") long accessMinutes,
			@Value("${app.jwt.reset-minutes}") long resetMinutes) {
		byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
		if (secretBytes.length < 32) {
			throw new IllegalStateException("app.jwt.secret debe tener al menos 32 bytes");
		}
		this.key = Keys.hmacShaKeyFor(secretBytes);
		this.accessMinutes = accessMinutes;
		this.resetMinutes = resetMinutes;
	}

	public String generateAccessToken(UserAccount user) {
		return generate(user, PURPOSE_ACCESS, accessMinutes);
	}

	public String generateResetToken(UserAccount user) {
		return generate(user, PURPOSE_RESET, resetMinutes);
	}

	public JwtPrincipal parseAccessToken(String token) {
		return parse(token, PURPOSE_ACCESS);
	}

	public JwtPrincipal parseResetToken(String token) {
		return parse(token, PURPOSE_RESET);
	}

	public long accessMinutes() {
		return accessMinutes;
	}

	public long resetMinutes() {
		return resetMinutes;
	}

	private String generate(UserAccount user, String purpose, long minutes) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(user.username().value())
				.claim("uid", user.id())
				.claim("role", user.role().name())
				.claim("purpose", purpose)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plusSeconds(minutes * 60)))
				.signWith(key)
				.compact();
	}

	private JwtPrincipal parse(String token, String expectedPurpose) {
		try {
			Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
			if (!expectedPurpose.equals(claims.get("purpose", String.class))) {
				throw new DomainException(ResponseCode.AUT_002);
			}
			Number userId = claims.get("uid", Number.class);
			return new JwtPrincipal(claims.getSubject(), userId.longValue(),
					RoleEnum.fromName(claims.get("role", String.class)));
		} catch (ExpiredJwtException exception) {
			throw new DomainException(ResponseCode.AUT_003);
		} catch (DomainException exception) {
			throw exception;
		} catch (JwtException | IllegalArgumentException exception) {
			throw new DomainException(ResponseCode.AUT_002);
		}
	}

	public record JwtPrincipal(String username, long userId, RoleEnum role) {
	}
}
