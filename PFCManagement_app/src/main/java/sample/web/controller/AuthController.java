package sample.web.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;
import sample.common.dao.entity.Users;
import sample.common.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private static final String SESSION_KEY_USER_UUID = "userUuid";

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	public Map<String, Object> signup(@RequestBody SignupRequest request, HttpSession session) {
		validateCredential(request.userName(), request.password());
		try {
			UUID userUuid = authService.signup(request.userName(), request.password());
			session.setAttribute(SESSION_KEY_USER_UUID, userUuid.toString());
			return Map.of("ok", true, "userUuid", userUuid.toString());
		} catch (IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
		}
	}

	@PostMapping("/login")
	public Map<String, Object> login(@RequestBody LoginRequest request, HttpSession session) {
		validateCredential(request.userName(), request.password());
		Users user = authService.login(request.userName(), request.password())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid user name or password"));
		session.setAttribute(SESSION_KEY_USER_UUID, user.getUuid().toString());
		return Map.of("ok", true, "userUuid", user.getUuid().toString(), "userName", user.getUserName());
	}

	@PostMapping("/logout")
	public Map<String, Object> logout(HttpSession session) {
		session.invalidate();
		return Map.of("ok", true);
	}

	@GetMapping("/me")
	public Map<String, Object> me(HttpSession session) {
		Object userUuid = session.getAttribute(SESSION_KEY_USER_UUID);
		if (userUuid == null) {
			return Map.of("authenticated", false);
		}
		return Map.of("authenticated", true, "userUuid", userUuid.toString());
	}

	private void validateCredential(String userName, String password) {
		if (userName == null || userName.isBlank() || password == null || password.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userName and password are required");
		}
	}

	public record SignupRequest(String userName, String password) {
	}

	public record LoginRequest(String userName, String password) {
	}
}
