package sample.web.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;

public final class SessionAuth {
	private static final String SESSION_KEY_USER_UUID = "userUuid";

	private SessionAuth() {
	}

	public static UUID requiredUserUuid(HttpSession session) {
		Object value = session.getAttribute(SESSION_KEY_USER_UUID);
		if (value == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required");
		}
		return UUID.fromString(value.toString());
	}
}
