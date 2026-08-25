package com.liuim.childagent.answer.validate.validator;

import com.liuim.childagent.answer.AgeAnswerPolicy;
import com.liuim.childagent.answer.validate.result.AnswerQuestionValidationResult;

import java.util.Objects;

/**
 * Uses question marks as a deterministic structural proxy for follow-up
 * questions. A question is counted only when meaningful content appears before
 * a Chinese or ASCII question mark. Consecutive terminators count once.
 */
public final class AnswerQuestionValidator {

	public AnswerQuestionValidationResult validate(String answer, AgeAnswerPolicy policy) {
		Objects.requireNonNull(answer, "Answer must not be null");
		Objects.requireNonNull(policy, "Age answer policy must not be null");

		int actualQuestions = countQuestions(answer);
		return new AnswerQuestionValidationResult(actualQuestions, policy.getMaxFollowUpQuestions());
	}

	private int countQuestions(String answer) {
		int questionCount = 0;
		boolean hasContent = false;

		for (int offset = 0; offset < answer.length();) {
			int codePoint = answer.codePointAt(offset);
			offset += Character.charCount(codePoint);

			if (isSentenceTerminator(codePoint)) {
				boolean containsQuestionTerminator = isQuestionTerminator(codePoint);

				while (offset < answer.length()) {
					int nextCodePoint = answer.codePointAt(offset);
					if (!isSentenceTerminator(nextCodePoint)) {
						break;
					}

					containsQuestionTerminator |= isQuestionTerminator(nextCodePoint);
					offset += Character.charCount(nextCodePoint);
				}

				if (hasContent && containsQuestionTerminator) {
					questionCount++;
				}
				hasContent = false;
			}
			else if (isLineBreak(codePoint)) {
				hasContent = false;
			}
			else if (isMeaningfulContent(codePoint)) {
				hasContent = true;
			}
		}

		return questionCount;
	}

	private boolean isQuestionTerminator(int codePoint) {
		return codePoint == '？' || codePoint == '?';
	}

	private boolean isSentenceTerminator(int codePoint) {
		return codePoint == '。'
			|| isQuestionTerminator(codePoint)
			|| codePoint == '！'
			|| codePoint == '!';
	}

	private boolean isLineBreak(int codePoint) {
		return codePoint == '\n' || codePoint == '\r';
	}

	private boolean isMeaningfulContent(int codePoint) {
		if (Character.isWhitespace(codePoint) || Character.isISOControl(codePoint)) {
			return false;
		}

		return switch (Character.getType(codePoint)) {
			case Character.CONNECTOR_PUNCTUATION,
				Character.DASH_PUNCTUATION,
				Character.START_PUNCTUATION,
				Character.END_PUNCTUATION,
				Character.INITIAL_QUOTE_PUNCTUATION,
				Character.FINAL_QUOTE_PUNCTUATION,
				Character.OTHER_PUNCTUATION -> false;
			default -> true;
		};
	}
}
