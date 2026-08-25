package com.liuim.childagent.answer.validate.validator;

import com.liuim.childagent.answer.AgeAnswerPolicy;
import com.liuim.childagent.answer.validate.result.AnswerBracketValidationResult;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/**
 * Checks round, square, book-style square, and curly brackets with a stack.
 * Quotes and angle brackets are not treated as brackets by this validator.
 */
public final class AnswerBracketValidator {

	/** 3～4岁回答可以使用单层括号，但不能在括号内继续嵌套括号。 */
	private static final int AGE_3_TO_4_MAX_NESTING_DEPTH = 1;

	public AnswerBracketValidationResult validate(String answer, AgeAnswerPolicy policy) {
		Objects.requireNonNull(answer, "Answer must not be null");
		Objects.requireNonNull(policy, "Age answer policy must not be null");

		return switch (policy) {
			case AGE_3_TO_4 -> inspectBrackets(answer, AGE_3_TO_4_MAX_NESTING_DEPTH);
		};
	}

	private AnswerBracketValidationResult inspectBrackets(String answer, int maxAllowedNestingDepth) {
		Deque<Character> expectedClosingBrackets = new ArrayDeque<>();
		int actualMaxNestingDepth = 0;
		boolean bracketsBalanced = true;

		for (int index = 0; index < answer.length(); index++) {
			char currentCharacter = answer.charAt(index);

			if (isOpeningBracket(currentCharacter)) {
				expectedClosingBrackets.push(expectedClosingBracket(currentCharacter));
				actualMaxNestingDepth = Math.max(actualMaxNestingDepth, expectedClosingBrackets.size());
			}
			else if (isClosingBracket(currentCharacter)) {
				if (expectedClosingBrackets.isEmpty()
					|| expectedClosingBrackets.pop() != currentCharacter) {
					bracketsBalanced = false;
				}
			}
		}

		if (!expectedClosingBrackets.isEmpty()) {
			bracketsBalanced = false;
		}

		return new AnswerBracketValidationResult(
			actualMaxNestingDepth,
			maxAllowedNestingDepth,
			bracketsBalanced
		);
	}

	private boolean isOpeningBracket(char character) {
		return character == '('
			|| character == '（'
			|| character == '['
			|| character == '【'
			|| character == '{';
	}

	private boolean isClosingBracket(char character) {
		return character == ')'
			|| character == '）'
			|| character == ']'
			|| character == '】'
			|| character == '}';
	}

	private char expectedClosingBracket(char openingBracket) {
		return switch (openingBracket) {
			case '(' -> ')';
			case '（' -> '）';
			case '[' -> ']';
			case '【' -> '】';
			case '{' -> '}';
			default -> throw new IllegalArgumentException("Unsupported opening bracket: " + openingBracket);
		};
	}
}
