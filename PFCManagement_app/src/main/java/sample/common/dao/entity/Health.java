package sample.common.dao.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class Health {
	private UUID id;
	private LocalDateTime date;
	private float weight;
	private float fatPercentage;

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public LocalDateTime getDateTime() {
		return date;
	}

	public void setDateTime(LocalDateTime date) {
		this.date = date;
	}

	public float getWeight() {
		return weight;
	}

	public void setWeight(float weight) {
		this.weight = weight;
	}

	public float getFatPercentage() {
		return fatPercentage;
	}

	public void setFatPercentage(float fatPercentage) {
		this.fatPercentage = fatPercentage;
	}

}
