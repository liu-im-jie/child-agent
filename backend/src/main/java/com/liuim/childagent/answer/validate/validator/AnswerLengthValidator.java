package com.liuim.childagent.answer.validate.validator;

import com.liuim.childagent.answer.AgeAnswerPolicy;
import com.liuim.childagent.answer.AnswerMode;
import com.liuim.childagent.answer.validate.result.AnswerLengthValidationResult;

import java.util.Objects;

/**
 * Validates answer length without changing or truncating model output. Every
 * Unicode code point in the raw answer is counted, including whitespace,
 * line breaks, and punctuation.
 */
public final class AnswerLengthValidator {

	public AnswerLengthValidationResult validate(
		String answer,
		AgeAnswerPolicy policy,
		AnswerMode answerMode
	) {
		Objects.requireNonNull(answer, "Answer must not be null");
		Objects.requireNonNull(policy, "Age answer policy must not be null");
		Objects.requireNonNull(answerMode, "Answer mode must not be null");

		int actualCharacters = answer.codePointCount(0, answer.length());
		int maxCharacters = policy.maxCharactersFor(answerMode);
		return new AnswerLengthValidationResult(actualCharacters, maxCharacters);
	}
}
