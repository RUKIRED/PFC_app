package sample.common.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Service;

import sample.common.dao.entity.Health;
import sample.common.dao.entity.UserData;
import sample.common.dao.repository.MealRepository;

@Service
public class DashboardService {
	private final MealService mealService;
	private final HealthService healthService;
	private final UserDataService userDataService;

	public DashboardService(MealService mealService,
			HealthService healthService,
			UserDataService userDataService) {
		this.mealService = mealService;
		this.healthService = healthService;
		this.userDataService = userDataService;
	}

	public DashboardView build(UUID userUuid) {
		MealRepository.Totals totals = mealService.getTodayTotals(userUuid);
		UserData goals = userDataService.getUserData(userUuid);
		Health health = healthService.getToday(userUuid).orElse(null);

		return new DashboardView(
				LocalDate.now(),
				totals,
				goals,
				health,
				totals.protein() - goals.getProteinG(),
				totals.fat() - goals.getFatG(),
				totals.carbohydrate() - goals.getCarbohydrateG(),
				totals.cal() - goals.getCalG());
	}

	public record DashboardView(LocalDate date,
			MealRepository.Totals totals,
			UserData goals,
			Health todayHealth,
			int proteinDiff,
			int fatDiff,
			int carbohydrateDiff,
			int calDiff) {
	}
}
