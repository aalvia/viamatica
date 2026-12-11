package com.viamatica.caja.infrastructure.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class TraceLogger {

	private static final Logger log = LoggerFactory.getLogger(TraceLogger.class);

	public void stateChange(String entity, Object id, String from, String to) {
		log.info("Cambio de estado entity={} id={} from={} to={} user={}", entity, id, from, to, currentUser());
	}

	public static String currentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()
				|| "anonymousUser".equals(authentication.getPrincipal())) {
			return "anonymous";
		}
		return authentication.getName();
	}
}
