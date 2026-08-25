package com.liuim.childagent.answer.validate.result;

/**
 * Immutable result of checking only the question count of an answer.
 *
 * @param actualQuestions 回答中通过问号识别出的实际问题数量。
 * @param maxQuestions    当前年龄阶段允许出现的最大问题数量。
 */
public record AnswerQuestionValidationResult(int actualQuestions, int maxQuestions) {

	public AnswerQuestionValidationResult {
		if (actualQuestions < 0) {
			throw new IllegalArgumentException("Actual questions must not be negative");
		}
		if (maxQuestions < 0) {
			throw new IllegalArgumentException("Maximum questions must not be negative");
		}

	}

	public boolean isWithinLimit() {
		return actualQuestions <= maxQuestions;
	}
}
