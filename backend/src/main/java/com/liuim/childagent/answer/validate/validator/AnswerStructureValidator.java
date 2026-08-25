package com.liuim.childagent.answer.validate.validator;

import com.liuim.childagent.answer.AgeAnswerPolicy;
import com.liuim.childagent.answer.AnswerMode;
import com.liuim.childagent.answer.validate.result.AnswerStructureValidationResult;

import java.util.Objects;

/**
 * Runs all deterministic answer structure checks through one entry point.
 * This validator does not evaluate knowledge correctness or content safety.
 */
public final class AnswerStructureValidator {

	private final AnswerLengthValidator lengthValidator = new AnswerLengthValidator();

	private final AnswerSentenceValidator sentenceValidator = new AnswerSentenceValidator();

	private final AnswerQuestionValidator questionValidator = new AnswerQuestionValidator();

	private final AnswerPresentationValidator presentationValidator = new AnswerPresentationValidator();

	private final AnswerBracketValidator bracketValidator = new AnswerBracketValidator();

	public AnswerStructureValidationResult validate(
		String answer,
		AgeAnswerPolicy policy,
		AnswerMode answerMode
	) {
		Objects.requireNonNull(answer, "Answer must not be null");
		Objects.requireNonNull(policy, "Age answer policy must not be null");
		Objects.requireNonNull(answerMode, "Answer mode must not be null");

		return new AnswerStructureValidationResult(
			lengthValidator.validate(answer, policy, answerMode),
			sentenceValidator.validate(answer, policy),
			questionValidator.validate(answer, policy),
			presentationValidator.validate(answer, policy),
			bracketValidator.validate(answer, policy)
		);
	}
}
