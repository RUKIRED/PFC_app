package sample.web.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import sample.common.service.DashboardService;

@RestController
@RequestMapping("/api/top")
public class TopController {
	private final DashboardService dashboardService;

	public TopController(DashboardService dashboardService) {
		this.dashboardService = dashboardService;
	}

	@GetMapping("/today")
	public DashboardService.DashboardView today(HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		return dashboardService.build(userUuid);
	}
}
