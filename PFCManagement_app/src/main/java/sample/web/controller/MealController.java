package sample.web.controller;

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
import sample.common.dao.repository.MealRepository;
import sample.common.service.MealService;

@RestController
@RequestMapping("/api/meals")
public class MealController {
	private final MealService mealService;

	public MealController(MealService mealService) {
		this.mealService = mealService;
	}

	@PostMapping("/today")
	public Map<String, Object> addToday(@RequestBody AddMealRequest request, HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		mealService.addTodayMeal(userUuid,
				request.protein(),
				request.fat(),
				request.carbohydrate(),
				request.cal(),
				request.timing());
		return Map.of("ok", true);
	}

	@GetMapping("/today")
	public MealRepository.Totals getToday(HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		return mealService.getTodayTotals(userUuid);
	}

	@GetMapping("/history")
	public List<MealRepository.DailyTotals> getHistory(@RequestParam(defaultValue = "0") int weekOffset,
			HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		return mealService.getWeekHistory(userUuid, weekOffset);
	}

	public record AddMealRequest(int protein, int fat, int carbohydrate, int cal, String timing) {
	}
}
