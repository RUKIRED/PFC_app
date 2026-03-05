package sample.common.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import sample.common.dao.entity.Health;
import sample.common.dao.repository.HealthRepository;

@Service
public class HealthService {
	private final HealthRepository healthRepository;

	public HealthService(HealthRepository healthRepository) {
		this.healthRepository = healthRepository;
	}

	public void upsertToday(UUID userUuid, Double weight, Double fatPercentage) {
		healthRepository.upsert(userUuid, LocalDate.now(), weight, fatPercentage);
	}

	public Optional<Health> getToday(UUID userUuid) {
		return healthRepository.findByDate(userUuid, LocalDate.now());
	}

	public List<Health> getRange(UUID userUuid, LocalDate from, LocalDate to) {
		return healthRepository.findInRange(userUuid, from, to);
	}
}
