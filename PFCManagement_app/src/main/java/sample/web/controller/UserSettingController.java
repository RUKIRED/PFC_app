package sample.web.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import sample.common.dao.entity.UserData;
import sample.common.service.UserDataService;

@RestController
@RequestMapping("/api/settings")
public class UserSettingController {
	private final UserDataService userDataService;

	public UserSettingController(UserDataService userDataService) {
		this.userDataService = userDataService;
	}

	@GetMapping
	public UserData get(HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		return userDataService.getUserData(userUuid);
	}

	@PostMapping
	public Map<String, Object> update(@RequestBody UpdateSettingRequest request, HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		userDataService.updateSettings(userUuid,
				request.userName(),
				request.password(),
				request.proteinG(),
				request.fatG(),
				request.carbohydrateG(),
				request.calG(),
				request.height(),
				request.targetWeight(),
				request.targetFatPercentage());
		return Map.of("ok", true);
	}

	public record UpdateSettingRequest(String userName,
			String password,
			int proteinG,
			int fatG,
			int carbohydrateG,
			int calG,
			int height,
			Double targetWeight,
			Double targetFatPercentage) {
	}
}
