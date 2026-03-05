package sample.common.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import sample.common.dao.repository.TrainingRepository;

@Service
public class TrainingService {
	private final TrainingRepository trainingRepository;

	public TrainingService(TrainingRepository trainingRepository) {
		this.trainingRepository = trainingRepository;
	}

	public List<TrainingRepository.MenuItem> getMenus(UUID userUuid) {
		return trainingRepository.listMenus(userUuid);
	}

	public void addMenu(UUID userUuid, String name) {
		trainingRepository.addMenu(userUuid, name);
	}

	public void addTodo(UUID userUuid, LocalDate date, int menuId, Integer plannedSets, Integer plannedReps) {
		trainingRepository.addTodo(userUuid, date, menuId, plannedSets, plannedReps);
	}

	public void markDone(UUID userUuid, int todoId) {
		trainingRepository.markTodoDone(userUuid, todoId);
	}

	public List<TrainingRepository.TodoItem> getTodayTodo(UUID userUuid) {
		return trainingRepository.listTodoByDate(userUuid, LocalDate.now());
	}

	public void addLog(UUID userUuid,
			LocalDate date,
			int menuId,
			int sets,
			int reps,
			Integer weightKg,
			String memo) {
		trainingRepository.addLog(userUuid, date, menuId, sets, reps, weightKg, memo);
	}

	public List<TrainingRepository.LogItem> getHistory(UUID userUuid, LocalDate from, LocalDate to) {
		return trainingRepository.listLogs(userUuid, from, to);
	}
}
