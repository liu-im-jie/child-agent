package com.liuim.childagent.answer;

import com.liuim.childagent.answer.validate.result.AnswerQuestionValidationResult;
import com.liuim.childagent.answer.validate.validator.AnswerQuestionValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("3～4岁回答问题数量校验")
class AnswerQuestionValidatorTests {

	private static final AgeAnswerPolicy POLICY = AgeAnswerPolicy.AGE_3_TO_4;

	private final AnswerQuestionValidator validator = new AnswerQuestionValidator();

	@Test
	@DisplayName("[AGE34-QUESTION-001] 陈述句没有问号，应识别为零个问题")
	void shouldCountStatementAsZeroQuestions() {
		AnswerQuestionValidationResult result = validator.validate("小狗喜欢跑步。", POLICY);

		assertEquals(0, result.actualQuestions());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-QUESTION-002] 一个中文问句应达到允许的问题数量上限")
	void shouldAcceptOneChineseQuestion() {
		AnswerQuestionValidationResult result = validator.validate("你喜欢小狗吗？", POLICY);

		assertEquals(1, result.actualQuestions());
		assertEquals(1, result.maxQuestions());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-QUESTION-003] 两个独立问句应超过允许上限")
	void shouldRejectTwoQuestions() {
		AnswerQuestionValidationResult result = validator.validate(
			"你喜欢小狗吗？你喜欢小猫吗？",
			POLICY
		);

		assertEquals(2, result.actualQuestions());
		assertFalse(result.isWithinLimit());
	}

	@ParameterizedTest(name = "[AGE34-QUESTION-004] 连续混合结束符 {0} 只应结束一个问题")
	@ValueSource(strings = { "真的吗？？?!", "真的吗！？", "Really!?" })
	void shouldTreatConsecutiveTerminatorsAsOneQuestion(String answer) {
		AnswerQuestionValidationResult result = validator.validate(answer, POLICY);

		assertEquals(1, result.actualQuestions());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-QUESTION-005] 纯问号没有实际提问内容，应识别为零个问题")
	void shouldIgnoreQuestionMarksWithoutContent() {
		AnswerQuestionValidationResult result = validator.validate("？？?", POLICY);

		assertEquals(0, result.actualQuestions());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-QUESTION-006] 英文问号也应结束一个问题")
	void shouldCountAsciiQuestionMark() {
		AnswerQuestionValidationResult result = validator.validate("Ready?", POLICY);

		assertEquals(1, result.actualQuestions());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-QUESTION-007] 句号和换行应清除前文，孤立问号不能借用上一句内容")
	void shouldNotReuseContentAcrossSentenceBoundary() {
		AnswerQuestionValidationResult result = validator.validate("小狗在睡觉。\n？", POLICY);

		assertEquals(0, result.actualQuestions());
		assertTrue(result.isWithinLimit());
	}

	@Test
	@DisplayName("[AGE34-QUESTION-008] 回答为空引用时应明确拒绝，不能当作零个问题")
	void shouldRejectNullAnswer() {
		assertThrows(NullPointerException.class, () -> validator.validate(null, POLICY));
	}
}
