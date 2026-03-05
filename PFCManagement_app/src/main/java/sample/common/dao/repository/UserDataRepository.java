package sample.common.dao.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import sample.common.dao.entity.UserData;

@Repository
public class UserDataRepository {
	private final JdbcClient jdbcClient;

	public UserDataRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public void createDefault(UUID userUuid) {
		jdbcClient.sql("""
				INSERT INTO public.user_data
				(user_uuid, protein_g, fat_g, carbohydrate_g, cal_g)
				VALUES (:userUuid, 0, 0, 0, 0)
				ON CONFLICT (user_uuid) DO NOTHING
				""")
				.param("userUuid", userUuid)
				.update();
	}

	public Optional<UserData> findByUserUuid(UUID userUuid) {
		return jdbcClient.sql("""
				SELECT user_uuid, protein_g, fat_g, carbohydrate_g, cal_g,
				       target_weight, target_fat_percentage
				FROM public.user_data
				WHERE user_uuid = :userUuid
				""")
				.param("userUuid", userUuid)
				.query((rs, rowNum) -> {
					UserData data = new UserData();
					data.setUserUuid((UUID) rs.getObject("user_uuid"));
					data.setProteinG(rs.getInt("protein_g"));
					data.setFatG(rs.getInt("fat_g"));
					data.setCarbohydrateG(rs.getInt("carbohydrate_g"));
					data.setCalG(rs.getInt("cal_g"));
					data.setTargetWeight((Double) rs.getObject("target_weight"));
					data.setTargetFatPercentage((Double) rs.getObject("target_fat_percentage"));
					return data;
				})
				.optional();
	}

	public int upsert(UUID userUuid,
			int proteinG,
			int fatG,
			int carbohydrateG,
			int calG,
			Double targetWeight,
			Double targetFatPercentage) {
		return jdbcClient.sql("""
				INSERT INTO public.user_data
				(user_uuid, protein_g, fat_g, carbohydrate_g, cal_g, target_weight, target_fat_percentage)
				VALUES
				(:userUuid, :proteinG, :fatG, :carbohydrateG, :calG, :targetWeight, :targetFatPercentage)
				ON CONFLICT (user_uuid)
				DO UPDATE SET
					protein_g = EXCLUDED.protein_g,
					fat_g = EXCLUDED.fat_g,
					carbohydrate_g = EXCLUDED.carbohydrate_g,
					cal_g = EXCLUDED.cal_g,
					target_weight = EXCLUDED.target_weight,
					target_fat_percentage = EXCLUDED.target_fat_percentage
				""")
				.param("userUuid", userUuid)
				.param("proteinG", proteinG)
				.param("fatG", fatG)
				.param("carbohydrateG", carbohydrateG)
				.param("calG", calG)
				.param("targetWeight", targetWeight)
				.param("targetFatPercentage", targetFatPercentage)
				.update();
	}
}
