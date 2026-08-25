package com.liuim.childagent.answer.validate.result;

import java.util.Objects;

/**
 * Immutable aggregate result of the deterministic answer structure checks.
 *
 * @param lengthValidation       回答字符数校验结果，保留实际字符数和当前模式上限。
 * @param sentenceValidation     回答句子数量校验结果，保留实际句数及年龄阶段允许范围。
 * @param questionValidation     回答问题数量校验结果，保留实际问题数及年龄阶段允许上限。
 * @param presentationValidation 回答排版结构校验结果，标识不适龄的 Markdown、表格和复杂编号。
 * @param bracketValidation      回答括号校验结果，保留最大嵌套深度及括号匹配状态。
 */
public record AnswerStructureValidationResult(
	AnswerLengthValidationResult lengthValidation,
	AnswerSentenceValidationResult sentenceValidation,
	AnswerQuestionValidationResult questionValidation,
	AnswerPresentationValidationResult presentationValidation,
	AnswerBracketValidationResult bracketValidation
) {

	public AnswerStructureValidationResult {
		Objects.requireNonNull(lengthValidation, "Length validation result must not be null");
		Objects.requireNonNull(sentenceValidation, "Sentence validation result must not be null");
		Objects.requireNonNull(questionValidation, "Question validation result must not be null");
		Objects.requireNonNull(presentationValidation, "Presentation validation result must not be null");
		Objects.requireNonNull(bracketValidation, "Bracket validation result must not be null");
	}

	/**
	 * Returns whether every included structural constraint is satisfied.
	 */
	public boolean isValid() {
		return lengthValidation.isWithinLimit()
			&& sentenceValidation.isWithinRange()
			&& questionValidation.isWithinLimit()
			&& presentationValidation.isValid()
			&& bracketValidation.isValid();
	}
}
