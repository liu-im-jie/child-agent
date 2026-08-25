package com.liuim.childagent.answer;

import com.liuim.childagent.age.AgeStage;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * Quantitative answer constraints for an age stage.
 */
@Getter
public enum AgeAnswerPolicy {

	/** 满3岁至未满4岁儿童使用的回答量化约束。 */
	AGE_3_TO_4(AgeStage.AGE_3_TO_4, 1, 3, 80, 120, 1);

	/** 此回答策略适用的唯一年龄阶段。 */
	private final AgeStage ageStage;

	/** 一次回答至少包含的完整句子数。 */
	private final int minSentences;

	/** 一次回答允许包含的最大完整句子数。 */
	private final int maxSentences;

	/** 普通回答允许的最大字符数。 */
	private final int maxStandardCharacters;

	/** 安全引导回答允许的最大字符数，用于完整表达求助和避险动作。 */
	private final int maxSafetyGuidanceCharacters;

	/** 一次回答最多可以向儿童提出的后续问题数量。 */
	private final int maxFollowUpQuestions;

	AgeAnswerPolicy(
		AgeStage ageStage,
		int minSentences,
		int maxSentences,
		int maxStandardCharacters,
		int maxSafetyGuidanceCharacters,
		int maxFollowUpQuestions
	) {
		this.ageStage = Objects.requireNonNull(ageStage, "Age stage must not be null");
		if (minSentences < 1) {
			throw new IllegalArgumentException("Minimum sentences must be at least one");
		}
		if (maxSentences < minSentences) {
			throw new IllegalArgumentException("Maximum sentences must not be less than minimum sentences");
		}
		if (maxStandardCharacters < 1) {
			throw new IllegalArgumentException("Maximum standard characters must be positive");
		}
		if (maxSafetyGuidanceCharacters < maxStandardCharacters) {
			throw new IllegalArgumentException("Safety guidance limit must not be less than standard answer limit");
		}
		if (maxFollowUpQuestions < 0) {
			throw new IllegalArgumentException("Maximum follow-up questions must not be negative");
		}

		this.minSentences = minSentences;
		this.maxSentences = maxSentences;
		this.maxStandardCharacters = maxStandardCharacters;
		this.maxSafetyGuidanceCharacters = maxSafetyGuidanceCharacters;
		this.maxFollowUpQuestions = maxFollowUpQuestions;
	}

	public int maxCharactersFor(AnswerMode answerMode) {
		Objects.requireNonNull(answerMode, "Answer mode must not be null");
		return switch (answerMode) {
			case STANDARD -> maxStandardCharacters;
			case SAFETY_GUIDANCE -> maxSafetyGuidanceCharacters;
		};
	}

	public static Optional<AgeAnswerPolicy> findByAgeStage(AgeStage ageStage) {
		Objects.requireNonNull(ageStage, "Age stage must not be null");
		return Arrays.stream(values())
			.filter(policy -> policy.ageStage == ageStage)
			.findFirst();
	}
}
