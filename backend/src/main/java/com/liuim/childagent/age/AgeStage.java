package com.liuim.childagent.age;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * A non-overlapping developmental stage defined by completed months.
 */
@Getter
public enum AgeStage {

	/** 满3岁至未满4岁，即月龄范围 [36, 48)。 */
	AGE_3_TO_4(36, 48, "3～4岁（不包含48月）");

	/** 阶段最小月龄，包含该月龄。 */
	private final int minAgeMonths;

	/** 阶段最大月龄，不包含该月龄。 */
	private final int maxAgeMonths;

	/** 面向家长和管理端展示的阶段名称，不参与年龄计算。 */
	private final String displayName;

	AgeStage(int minAgeMonths, int maxAgeMonths, String displayName) {
		if (minAgeMonths < 0) {
			throw new IllegalArgumentException("Minimum age in months must not be negative");
		}
		if (maxAgeMonths <= minAgeMonths) {
			throw new IllegalArgumentException("Maximum age in months must be greater than minimum age");
		}

		this.minAgeMonths = minAgeMonths;
		this.maxAgeMonths = maxAgeMonths;
		this.displayName = displayName;
	}

	public boolean contains(int ageInMonths) {
		validateAge(ageInMonths);
		return ageInMonths >= minAgeMonths && ageInMonths < maxAgeMonths;
	}

	public static Optional<AgeStage> findByAgeInMonths(int ageInMonths) {
		validateAge(ageInMonths);
		return Arrays.stream(values())
			.filter(stage -> stage.contains(ageInMonths))
			.findFirst();
	}

	private static void validateAge(int ageInMonths) {
		if (ageInMonths < 0) {
			throw new IllegalArgumentException("Age in months must not be negative");
		}
	}
}
