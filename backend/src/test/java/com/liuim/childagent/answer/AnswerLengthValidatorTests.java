package com.liuim.childagent.answer;

import com.liuim.childagent.answer.validate.result.AnswerLengthValidationResult;
import com.liuim.childagent.answer.validate.validator.AnswerLengthValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("3～4岁回答字符数校验")
class AnswerLengthValidatorTests {

	private static final AgeAnswerPolicy POLICY = AgeAnswerPolicy.AGE_3_TO_4;

	private final AnswerLengthValidator validator = new AnswerLengthValidator();

	@Test
	@DisplayName("[AGE34-LENGTH-001] 普通回答恰好80个字符时应通过")
	void shouldAcceptStandardAnswerAtCharacterLimit() {
		AnswerLengthValidationResult result = validator.validate(
			"小".repeat(80),
			POLICY,
			AnswerMode.STANDARD
		);

		assertEquals(80, result.actualCharacters());
		assertEquals(80, result.maxCharacters());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-LENGTH-002] 普通回答达到81个字符时应判定超限")
	void shouldRejectStandardAnswerAboveCharacterLimit() {
		AnswerLengthValidationResult result = validator.validate(
			"小".repeat(81),
			POLICY,
			AnswerMode.STANDARD
		);

		assertEquals(81, result.actualCharacters());
		assertFalse(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-LENGTH-003] 安全引导恰好120个字符时应通过")
	void shouldAcceptSafetyGuidanceAtCharacterLimit() {
		AnswerLengthValidationResult result = validator.validate(
			"安".repeat(120),
			POLICY,
			AnswerMode.SAFETY_GUIDANCE
		);

		assertEquals(120, result.actualCharacters());
		assertEquals(120, result.maxCharacters());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-LENGTH-004] 安全引导达到121个字符时应判定超限")
	void shouldRejectSafetyGuidanceAboveCharacterLimit() {
		AnswerLengthValidationResult result = validator.validate(
			"安".repeat(121),
			POLICY,
			AnswerMode.SAFETY_GUIDANCE
		);

		assertEquals(121, result.actualCharacters());
		assertFalse(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-LENGTH-005] emoji应按一个Unicode字符计算而不是两个UTF-16编码单元")
	void shouldCountEmojiAsOneUnicodeCharacter() {
		AnswerLengthValidationResult result = validator.validate(
			"😀".repeat(80),
			POLICY,
			AnswerMode.STANDARD
		);

		assertEquals(80, result.actualCharacters());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-LENGTH-006] 回答为空引用时应明确拒绝，不能当作空字符串")
	void shouldRejectNullAnswer() {
		assertThrows(
			NullPointerException.class,
			() -> validator.validate(null, POLICY, AnswerMode.STANDARD)
		);
	}

	@Test
	@DisplayName("[AGE34-LENGTH-007] 空格、换行和标点属于原始输出内容，应计入字符数")
	void shouldCountWhitespaceLineBreaksAndPunctuation() {
		AnswerLengthValidationResult result = validator.validate(
			"你好， 世界！\n",
			POLICY,
			AnswerMode.STANDARD
		);

		assertEquals(8, result.actualCharacters());
	}
}
