package sample.common.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import sample.common.dao.repository.MealRepository;

@Service
public class MealService {
	private final MealRepository mealRepository;

	public MealService(MealRepository mealRepository) {
		this.mealRepository = mealRepository;
	}

	public void addTodayMeal(UUID userUuid,
			int protein,
			int fat,
			int carbohydrate,
			int cal,
			String timing) {
		mealRepository.addMeal(userUuid, LocalDate.now(), protein, fat, carbohydrate, cal, timing);
	}

	public MealRepository.Totals getTodayTotals(UUID userUuid) {
		return mealRepository.sumByDate(userUuid, LocalDate.now());
	}

	public List<MealRepository.DailyTotals> getWeekHistory(UUID userUuid, int weekOffset) {
		LocalDate today = LocalDate.now();
		LocalDate weekStart = today.with(DayOfWeek.MONDAY).plusWeeks(weekOffset);
		LocalDate weekEnd = weekStart.plusDays(6);

		List<MealRepository.DailyTotals> rows = mealRepository.sumInRange(userUuid, weekStart, weekEnd);
		Map<LocalDate, MealRepository.DailyTotals> byDate = new HashMap<>();
		for (MealRepository.DailyTotals row : rows) {
			byDate.put(row.date(), row);
		}

		return weekStart.datesUntil(weekEnd.plusDays(1))
				.map(d -> byDate.getOrDefault(d, new MealRepository.DailyTotals(d, 0, 0, 0, 0)))
				.toList();
	}
}
