package sample.common.dao.entity;

import java.util.UUID;

public class UserData {
	private UUID id;
	private int proteinG;
	private int fatG;
	private int carbohydrateG;
	private int calG;
	private int height;

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public int getProteinG() {
		return proteinG;
	}

	public void setProteinG(int proteinG) {
		this.proteinG = proteinG;
	}

	public int getFatG() {
		return fatG;
	}

	public void setFatG(int fatG) {
		this.fatG = fatG;
	}

	public int getCarbohydrateG() {
		return carbohydrateG;
	}

	public void setCarbohydrateG(int carbohydrateG) {
		this.carbohydrateG = carbohydrateG;
	}

	public int getCalG() {
		return calG;
	}

	public void setCalG(int calG) {
		this.calG = calG;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

}
