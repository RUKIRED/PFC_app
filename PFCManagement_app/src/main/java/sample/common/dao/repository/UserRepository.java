package sample.common.dao.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import sample.common.dao.entity.Users;

@Repository
public class UserRepository {
	private final JdbcClient jdbcClient;

	public UserRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public Optional<Users> findByUserName(String userName) {
		return jdbcClient.sql("""
				SELECT uuid, user_name, password, height
				FROM public.users
				WHERE user_name = :userName
				""")
				.param("userName", userName)
				.query((rs, rowNum) -> {
					Users user = new Users();
					user.setUuid((UUID) rs.getObject("uuid"));
					user.setUserName(rs.getString("user_name"));
					user.setPassword(rs.getString("password"));
					user.setHeight((Integer) rs.getObject("height"));
					return user;
				})
				.optional();
	}

	public Optional<Users> findByUuid(UUID userUuid) {
		return jdbcClient.sql("""
				SELECT uuid, user_name, password, height
				FROM public.users
				WHERE uuid = :userUuid
				""")
				.param("userUuid", userUuid)
				.query((rs, rowNum) -> {
					Users user = new Users();
					user.setUuid((UUID) rs.getObject("uuid"));
					user.setUserName(rs.getString("user_name"));
					user.setPassword(rs.getString("password"));
					user.setHeight((Integer) rs.getObject("height"));
					return user;
				})
				.optional();
	}

	public UUID createUser(String userName, String hashedPassword) {
		return jdbcClient.sql("""
				INSERT INTO public.users (user_name, password, birth_date, height)
				VALUES (:userName, :password, :birthDate, :height)
				RETURNING uuid
				""")
				.param("userName", userName)
				.param("password", hashedPassword)
				.param("birthDate", java.time.LocalDate.now())
				.param("height", 170)
				.query(UUID.class)
				.single();
	}

	public int updateUser(UUID userUuid, String userName, String hashedPassword, Integer height) {
		if (hashedPassword == null) {
			return jdbcClient.sql("""
					UPDATE public.users
					SET user_name = :userName,
					    height = :height
					WHERE uuid = :userUuid
					""")
					.param("userName", userName)
					.param("height", height)
					.param("userUuid", userUuid)
					.update();
		}

		return jdbcClient.sql("""
				UPDATE public.users
				SET user_name = :userName,
				    password = :password,
				    height = :height
				WHERE uuid = :userUuid
				""")
				.param("userName", userName)
				.param("password", hashedPassword)
				.param("height", height)
				.param("userUuid", userUuid)
				.update();
	}
}
