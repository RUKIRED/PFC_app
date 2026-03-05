package sample.common.dao.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class MealData {
	private int mealId;
	private UUID id;
	private LocalDateTime date;
	private int protein;
	private int fat;
	private int carbohydrate;
	private int cal;
	private String timeing;

	public int getMealId() {
		return mealId;
	}

	public void setMealId(int mealId) {
		this.mealId = mealId;
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public LocalDateTime getDate() {
		return date;
	}

	public void setDate(LocalDateTime date) {
		this.date = date;
	}

	public int getProtein() {
		return protein;
	}

	public void setProtein(int protein) {
		this.protein = protein;
	}

	public int getFat() {
		return fat;
	}

	public void setFat(int fat) {
		this.fat = fat;
	}

	public int getCarbohydrate() {
		return carbohydrate;
	}

	public void setCarbohydrate(int carbohydrate) {
		this.carbohydrate = carbohydrate;
	}

	public int getCal() {
		return cal;
	}

	public void setCal(int cal) {
		this.cal = cal;
	}

	public String getTimeing() {
		return timeing;
	}

	public void setTimeing(String timeing) {
		this.timeing = timeing;
	}

}
