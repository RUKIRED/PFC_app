package sample.common.dao.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TrainingRepository {
	private final JdbcClient jdbcClient;

	public TrainingRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public List<MenuItem> listMenus(UUID userUuid) {
		return jdbcClient.sql("""
				SELECT id, name, is_active
				FROM public.training_menu
				WHERE user_uuid = :userUuid
				ORDER BY name ASC
				""")
				.param("userUuid", userUuid)
				.query((rs, rowNum) -> new MenuItem(
						rs.getInt("id"),
						rs.getString("name"),
						rs.getBoolean("is_active")))
				.list();
	}

	public int addMenu(UUID userUuid, String name) {
		return jdbcClient.sql("""
				INSERT INTO public.training_menu (user_uuid, name, is_active)
				VALUES (:userUuid, :name, true)
				""")
				.param("userUuid", userUuid)
				.param("name", name)
				.update();
	}

	public int addTodo(UUID userUuid, LocalDate date, int menuId, Integer plannedSets, Integer plannedReps) {
		return jdbcClient.sql("""
				INSERT INTO public.training_todo
				(user_uuid, date, menu_id, planned_sets, planned_reps, done)
				VALUES (:userUuid, :date, :menuId, :plannedSets, :plannedReps, false)
				""")
				.param("userUuid", userUuid)
				.param("date", date)
				.param("menuId", menuId)
				.param("plannedSets", plannedSets)
				.param("plannedReps", plannedReps)
				.update();
	}

	public int markTodoDone(UUID userUuid, int todoId) {
		return jdbcClient.sql("""
				UPDATE public.training_todo
				SET done = true,
				    done_at = now()
				WHERE id = :todoId
				  AND user_uuid = :userUuid
				""")
				.param("todoId", todoId)
				.param("userUuid", userUuid)
				.update();
	}

	public List<TodoItem> listTodoByDate(UUID userUuid, LocalDate date) {
		return jdbcClient.sql("""
				SELECT t.id, t.date, t.menu_id, m.name AS menu_name,
				       t.planned_sets, t.planned_reps, t.done, t.done_at
				FROM public.training_todo t
				JOIN public.training_menu m
				  ON t.menu_id = m.id
				WHERE t.user_uuid = :userUuid
				  AND t.date = :date
				ORDER BY t.id ASC
				""")
				.param("userUuid", userUuid)
				.param("date", date)
				.query((rs, rowNum) -> new TodoItem(
						rs.getInt("id"),
						rs.getObject("date", LocalDate.class),
						rs.getInt("menu_id"),
						rs.getString("menu_name"),
						(Integer) rs.getObject("planned_sets"),
						(Integer) rs.getObject("planned_reps"),
						rs.getBoolean("done"),
						rs.getTimestamp("done_at") == null ? null : rs.getTimestamp("done_at").toInstant()))
				.list();
	}

	public int addLog(UUID userUuid,
			LocalDate date,
			int menuId,
			int sets,
			int reps,
			Integer weightKg,
			String memo) {
		return jdbcClient.sql("""
				INSERT INTO public.training_log
				(user_uuid, date, menu_id, sets, reps, memo)
				VALUES (:userUuid, :date, :menuId, :sets, :reps, :memo)
				""")
				.param("userUuid", userUuid)
				.param("date", date)
				.param("menuId", menuId)
				.param("sets", sets)
				.param("reps", reps)
				.param("memo", memo)
				.update();
	}

	public List<LogItem> listLogs(UUID userUuid, LocalDate from, LocalDate to) {
		return jdbcClient.sql("""
				SELECT l.id, l.date, l.menu_id, m.name AS menu_name,
				       l.sets, l.reps, l.memo
				FROM public.training_log l
				JOIN public.training_menu m
				  ON l.menu_id = m.id
				WHERE l.user_uuid = :userUuid
				  AND l.date BETWEEN :from AND :to
				ORDER BY l.date DESC, l.id DESC
				""")
				.param("userUuid", userUuid)
				.param("from", from)
				.param("to", to)
				.query((rs, rowNum) -> new LogItem(
						rs.getInt("id"),
						rs.getObject("date", LocalDate.class),
						rs.getInt("menu_id"),
						rs.getString("menu_name"),
						rs.getInt("sets"),
						rs.getInt("reps"),
						null,
						rs.getString("memo")))
				.list();
	}

	public record MenuItem(int id, String name, boolean active) {
	}

	public record TodoItem(int id,
			LocalDate date,
			int menuId,
			String menuName,
			Integer plannedSets,
			Integer plannedReps,
			boolean done,
			java.time.Instant doneAt) {
	}

	public record LogItem(int id,
			LocalDate date,
			int menuId,
			String menuName,
			int sets,
			int reps,
			Integer weightKg,
			String memo) {
	}
}
