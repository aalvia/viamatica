package com.viamatica.caja.application.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.repository.UserRepository;

@Component
public class CurrentUser {

	private final UserRepository users;

	public CurrentUser(UserRepository users) {
		this.users = users;
	}

	public UserAccount require() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()
				|| "anonymousUser".equals(authentication.getPrincipal())) {
			throw new DomainException(ResponseCode.AUT_002);
		}
		return users.findByUsername(authentication.getName())
				.orElseThrow(() -> new DomainException(ResponseCode.AUT_002));
	}
}
