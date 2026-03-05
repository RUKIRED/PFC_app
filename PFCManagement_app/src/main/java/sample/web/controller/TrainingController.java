package sample.web.controller;

import java.time.LocalDate;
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
import sample.common.dao.repository.TrainingRepository;
import sample.common.service.TrainingService;

@RestController
@RequestMapping("/api/training")
public class TrainingController {
	private final TrainingService trainingService;

	public TrainingController(TrainingService trainingService) {
		this.trainingService = trainingService;
	}

	@GetMapping("/menus")
	public List<TrainingRepository.MenuItem> menus(HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		return trainingService.getMenus(userUuid);
	}

	@PostMapping("/menus")
	public Map<String, Object> addMenu(@RequestBody AddMenuRequest request, HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		trainingService.addMenu(userUuid, request.name());
		return Map.of("ok", true);
	}

	@GetMapping("/todo/today")
	public List<TrainingRepository.TodoItem> todayTodo(HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		return trainingService.getTodayTodo(userUuid);
	}

	@PostMapping("/todo")
	public Map<String, Object> addTodo(@RequestBody AddTodoRequest request, HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		LocalDate date = request.date() == null ? LocalDate.now() : request.date();
		trainingService.addTodo(userUuid, date, request.menuId(), request.plannedSets(), request.plannedReps());
		return Map.of("ok", true);
	}

	@PostMapping("/todo/done")
	public Map<String, Object> done(@RequestBody DoneTodoRequest request, HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		trainingService.markDone(userUuid, request.todoId());
		return Map.of("ok", true);
	}

	@PostMapping("/log")
	public Map<String, Object> addLog(@RequestBody AddLogRequest request, HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		LocalDate date = request.date() == null ? LocalDate.now() : request.date();
		trainingService.addLog(userUuid,
				date,
				request.menuId(),
				request.sets(),
				request.reps(),
				request.weightKg(),
				request.memo());
		return Map.of("ok", true);
	}

	@GetMapping("/history")
	public List<TrainingRepository.LogItem> history(@RequestParam(required = false) LocalDate from,
			@RequestParam(required = false) LocalDate to,
			HttpSession session) {
		UUID userUuid = SessionAuth.requiredUserUuid(session);
		LocalDate end = to == null ? LocalDate.now() : to;
		LocalDate start = from == null ? end.minusDays(29) : from;
		return trainingService.getHistory(userUuid, start, end);
	}

	public record AddMenuRequest(String name) {
	}

	public record AddTodoRequest(LocalDate date, int menuId, Integer plannedSets, Integer plannedReps) {
	}

	public record DoneTodoRequest(int todoId) {
	}

	public record AddLogRequest(LocalDate date,
			int menuId,
			int sets,
			int reps,
			Integer weightKg,
			String memo) {
	}
}
