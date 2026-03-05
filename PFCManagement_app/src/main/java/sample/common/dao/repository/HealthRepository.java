package sample.common.dao.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import sample.common.dao.entity.Health;

@Repository
public class HealthRepository {
	private final JdbcClient jdbcClient;

	public HealthRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public int upsert(UUID userUuid, LocalDate date, Double weight, Double fatPercentage) {
		return jdbcClient.sql("""
				INSERT INTO public.health (user_uuid, date, weight, fat_percentage)
				VALUES (:userUuid, :date, :weight, :fatPercentage)
				ON CONFLICT (user_uuid, date)
				DO UPDATE SET
					weight = EXCLUDED.weight,
					fat_percentage = EXCLUDED.fat_percentage
				""")
				.param("userUuid", userUuid)
				.param("date", date)
				.param("weight", weight)
				.param("fatPercentage", fatPercentage)
				.update();
	}

	public Optional<Health> findByDate(UUID userUuid, LocalDate date) {
		return jdbcClient.sql("""
				SELECT user_uuid, date, weight, fat_percentage
				FROM public.health
				WHERE user_uuid = :userUuid
				  AND date = :date
				""")
				.param("userUuid", userUuid)
				.param("date", date)
				.query((rs, rowNum) -> {
					Health health = new Health();
					health.setUserUuid((UUID) rs.getObject("user_uuid"));
					health.setDate(rs.getObject("date", LocalDate.class));
					health.setWeight((Double) rs.getObject("weight"));
					health.setFatPercentage((Double) rs.getObject("fat_percentage"));
					return health;
				})
				.optional();
	}

	public List<Health> findInRange(UUID userUuid, LocalDate from, LocalDate to) {
		return jdbcClient.sql("""
				SELECT user_uuid, date, weight, fat_percentage
				FROM public.health
				WHERE user_uuid = :userUuid
				  AND date BETWEEN :from AND :to
				ORDER BY date ASC
				""")
				.param("userUuid", userUuid)
				.param("from", from)
				.param("to", to)
				.query((rs, rowNum) -> {
					Health health = new Health();
					health.setUserUuid((UUID) rs.getObject("user_uuid"));
					health.setDate(rs.getObject("date", LocalDate.class));
					health.setWeight((Double) rs.getObject("weight"));
					health.setFatPercentage((Double) rs.getObject("fat_percentage"));
					return health;
				})
				.list();
	}
}
