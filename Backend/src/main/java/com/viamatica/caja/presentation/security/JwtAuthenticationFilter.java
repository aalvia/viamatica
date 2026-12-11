package com.viamatica.caja.presentation.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.infrastructure.security.JwtTokenService;
import com.viamatica.caja.infrastructure.security.JwtTokenService.JwtPrincipal;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtTokenService tokens;
	private final SecurityErrorWriter errors;

	public JwtAuthenticationFilter(JwtTokenService tokens, SecurityErrorWriter errors) {
		this.tokens = tokens;
		this.errors = errors;
	}

	@Override
	protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
			@NonNull FilterChain filterChain) throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header == null || !header.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}
		String token = header.substring(7).trim();
		try {
			JwtPrincipal principal = tokens.parseAccessToken(token);
			var authentication = new UsernamePasswordAuthenticationToken(principal.username(), null,
					List.of(new SimpleGrantedAuthority("ROLE_" + principal.role().name())));
			authentication.setDetails(principal.userId());
			SecurityContextHolder.getContext().setAuthentication(authentication);
			filterChain.doFilter(request, response);
		} catch (DomainException exception) {
			SecurityContextHolder.clearContext();
			errors.write(response, statusOf(exception.responseCode()), exception.responseCode());
		}
	}

	private static HttpStatus statusOf(ResponseCode code) {
		return code == ResponseCode.AUT_003 ? HttpStatus.UNAUTHORIZED : HttpStatus.UNAUTHORIZED;
	}
}
