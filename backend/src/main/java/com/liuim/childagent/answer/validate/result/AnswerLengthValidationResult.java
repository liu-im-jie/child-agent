package com.liuim.childagent.answer.validate.result;

/**
 * Immutable result of checking only the character length of an answer.
 *
 * @param actualCharacters 回答实际包含的 Unicode 字符数量。
 * @param maxCharacters    当前年龄阶段和回答模式允许的最大字符数量。
 */
public record AnswerLengthValidationResult(int actualCharacters, int maxCharacters) {

	public AnswerLengthValidationResult {
		if (actualCharacters < 0) {
			throw new IllegalArgumentException("Actual characters must not be negative");
		}
		if (maxCharacters < 1) {
			throw new IllegalArgumentException("Maximum characters must be positive");
		}

	}

	public boolean isWithinLimit() {
		return actualCharacters <= maxCharacters;
	}
}
