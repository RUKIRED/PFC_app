package sample.common.dao.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class MealRepository {
	private final JdbcClient jdbcClient;

	public MealRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public int addMeal(UUID userUuid,
			LocalDate date,
			int protein,
			int fat,
			int carbohydrate,
			int cal,
			String timing) {
		return jdbcClient.sql("""
				INSERT INTO public.meal_data
				(user_uuid, date, protein, fat, carbohydrate, cal, timing)
				VALUES (:userUuid, :date, :protein, :fat, :carbohydrate, :cal, :timing)
				""")
				.param("userUuid", userUuid)
				.param("date", date)
				.param("protein", protein)
				.param("fat", fat)
				.param("carbohydrate", carbohydrate)
				.param("cal", cal)
				.param("timing", timing)
				.update();
	}

	public Totals sumByDate(UUID userUuid, LocalDate date) {
		return jdbcClient.sql("""
				SELECT
					COALESCE(SUM(protein), 0) AS protein,
					COALESCE(SUM(fat), 0) AS fat,
					COALESCE(SUM(carbohydrate), 0) AS carbohydrate,
					COALESCE(SUM(cal), 0) AS cal
				FROM public.meal_data
				WHERE user_uuid = :userUuid
				  AND date = :date
				""")
				.param("userUuid", userUuid)
				.param("date", date)
				.query((rs, rowNum) -> new Totals(
						rs.getInt("protein"),
						rs.getInt("fat"),
						rs.getInt("carbohydrate"),
						rs.getInt("cal")))
				.single();
	}

	public List<DailyTotals> sumInRange(UUID userUuid, LocalDate from, LocalDate to) {
		return jdbcClient.sql("""
				SELECT
					date,
					COALESCE(SUM(protein), 0) AS protein,
					COALESCE(SUM(fat), 0) AS fat,
					COALESCE(SUM(carbohydrate), 0) AS carbohydrate,
					COALESCE(SUM(cal), 0) AS cal
				FROM public.meal_data
				WHERE user_uuid = :userUuid
				  AND date BETWEEN :from AND :to
				GROUP BY date
				ORDER BY date ASC
				""")
				.param("userUuid", userUuid)
				.param("from", from)
				.param("to", to)
				.query((rs, rowNum) -> new DailyTotals(
						rs.getObject("date", LocalDate.class),
						rs.getInt("protein"),
						rs.getInt("fat"),
						rs.getInt("carbohydrate"),
						rs.getInt("cal")))
				.list();
	}

	public record Totals(int protein, int fat, int carbohydrate, int cal) {
	}

	public record DailyTotals(LocalDate date, int protein, int fat, int carbohydrate, int cal) {
	}
}
