package sample.web.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import sample.common.dao.entity.Health;
import sample.common.service.HealthService;

@RestController
@RequestMapping("/api/health")
public class HealthController {
	private final HealthService healthService;

	public HealthController(HealthService healthService) {
		this.healthService = healthService;
	}

	@PostMapping("/today")
	public Map<String, Object> upsertToday(@RequestBody UpsertHealthRequest request, HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		healthService.upsertToday(userUuid, request.weight(), request.fatPercentage());
		return Map.of("ok", true);
	}

	@GetMapping("/today")
	public Health getToday(HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		return healthService.getToday(userUuid).orElse(null);
	}

	@GetMapping("/history")
	public List<Health> history(@RequestParam(required = false) LocalDate from,
			@RequestParam(required = false) LocalDate to,
			HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		LocalDate end = to == null ? LocalDate.now() : to;
		LocalDate start = from == null ? end.minusDays(29) : from;
		return healthService.getRange(userUuid, start, end);
	}

	public record UpsertHealthRequest(Double weight, Double fatPercentage) {
	}
}
