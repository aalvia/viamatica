package com.viamatica.caja.infrastructure.logging;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

	public static final String TRACE_ID = "traceId";

	private static final Logger log = LoggerFactory.getLogger(TraceIdFilter.class);

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String traceId = UUID.randomUUID().toString();
		MDC.put(TRACE_ID, traceId);
		response.setHeader("X-Trace-Id", traceId);
		try {
			filterChain.doFilter(request, response);
			String user = TraceLogger.currentUser();
			if (response.getStatus() >= 400) {
				log.warn("Petición con error method={} endpoint={} status={} user={}", request.getMethod(),
						request.getRequestURI(), response.getStatus(), user);
			} else {
				log.info("Petición method={} endpoint={} status={} user={}", request.getMethod(),
						request.getRequestURI(), response.getStatus(), user);
			}
		} catch (Exception exception) {
			log.error("Error no controlado method={} endpoint={} user={}", request.getMethod(),
					request.getRequestURI(), TraceLogger.currentUser(), exception);
			throw exception;
		} finally {
			MDC.remove(TRACE_ID);
		}
	}
}
