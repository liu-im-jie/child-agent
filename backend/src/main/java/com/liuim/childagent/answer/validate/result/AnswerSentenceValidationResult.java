package com.liuim.childagent.answer.validate.result;

/**
 * Immutable result of checking only the sentence count of an answer.
 *
 * @param actualSentences 回答中识别出的实际完整句子数量。
 * @param minSentences    当前年龄阶段要求的最少完整句子数量。
 * @param maxSentences    当前年龄阶段允许的最大完整句子数量。
 */
public record AnswerSentenceValidationResult(int actualSentences, int minSentences, int maxSentences) {

	public AnswerSentenceValidationResult {
		if (actualSentences < 0) {
			throw new IllegalArgumentException("Actual sentences must not be negative");
		}
		if (minSentences < 1) {
			throw new IllegalArgumentException("Minimum sentences must be at least one");
		}
		if (maxSentences < minSentences) {
			throw new IllegalArgumentException("Maximum sentences must not be less than minimum sentences");
		}

	}

	public boolean isWithinRange() {
		return actualSentences >= minSentences && actualSentences <= maxSentences;
	}
}
