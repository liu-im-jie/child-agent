package com.liuim.childagent.answer.validate.validator;

import com.liuim.childagent.answer.AgeAnswerPolicy;
import com.liuim.childagent.answer.validate.result.AnswerSentenceValidationResult;

import java.util.Objects;

/**
 * Counts sentences using deterministic punctuation rules and validates the
 * result without changing the answer. Chinese full stops, question marks,
 * exclamation marks, and line breaks end a sentence. Consecutive terminators
 * count as one sentence.
 */
public final class AnswerSentenceValidator {

	public AnswerSentenceValidationResult validate(String answer, AgeAnswerPolicy policy) {
		Objects.requireNonNull(answer, "Answer must not be null");
		Objects.requireNonNull(policy, "Age answer policy must not be null");

		int actualSentences = countSentences(answer);
		return new AnswerSentenceValidationResult(
			actualSentences,
			policy.getMinSentences(),
			policy.getMaxSentences()
		);
	}

	private int countSentences(String answer) {
		int sentenceCount = 0;
		boolean hasContent = false;

		for (int offset = 0; offset < answer.length();) {
			int codePoint = answer.codePointAt(offset);
			offset += Character.charCount(codePoint);

			if (isSentenceTerminator(codePoint) || isLineBreak(codePoint)) {
				if (hasContent) {
					sentenceCount++;
					hasContent = false;
				}
			}
			else if (isMeaningfulContent(codePoint)) {
				hasContent = true;
			}
		}

		return hasContent ? sentenceCount + 1 : sentenceCount;
	}

	private boolean isSentenceTerminator(int codePoint) {
		return codePoint == '。'
			|| codePoint == '！'
			|| codePoint == '!'
			|| codePoint == '？'
			|| codePoint == '?';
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
