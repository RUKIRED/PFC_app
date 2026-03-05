package sample.common.dao.entity;

import java.time.LocalDate;
import java.util.UUID;

public class Health {
	private UUID userUuid;
	private LocalDate date;
	private Double weight;
	private Double fatPercentage;

	public UUID getUserUuid() {
		return userUuid;
	}

	public void setUserUuid(UUID userUuid) {
		this.userUuid = userUuid;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public Double getWeight() {
		return weight;
	}

	public void setWeight(Double weight) {
		this.weight = weight;
	}

	public Double getFatPercentage() {
		return fatPercentage;
	}

	public void setFatPercentage(Double fatPercentage) {
		this.fatPercentage = fatPercentage;
	}
}
