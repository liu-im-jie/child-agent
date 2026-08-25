package com.liuim.childagent.answer;

import com.liuim.childagent.answer.validate.result.AnswerSentenceValidationResult;
import com.liuim.childagent.answer.validate.validator.AnswerSentenceValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("3～4岁回答句子数量校验")
class AnswerSentenceValidatorTests {

	private static final AgeAnswerPolicy POLICY = AgeAnswerPolicy.AGE_3_TO_4;

	private final AnswerSentenceValidator validator = new AnswerSentenceValidator();

	@Test
	@DisplayName("[AGE34-SENTENCE-001] 没有结束标点的简短文本应识别为一句")
	void shouldCountTextWithoutTerminatorAsOneSentence() {
		AnswerSentenceValidationResult result = validator.validate("小狗在睡觉", POLICY);

		assertEquals(1, result.actualSentences());
		assertTrue(result.isWithinRange());
	}

	@Test
	@DisplayName("[AGE34-SENTENCE-002] 三个使用不同结束标点的句子应达到允许上限")
	void shouldAcceptThreeSentencesWithDifferentTerminators() {
		AnswerSentenceValidationResult result = validator.validate(
			"小狗会叫。小猫会喵！小鸟会唱歌？",
			POLICY
		);

		assertEquals(3, result.actualSentences());
		assertEquals(3, result.maxSentences());
		assertTrue(result.isWithinRange());
	}

	@Test
	@DisplayName("[AGE34-SENTENCE-003] 四个句子应超过3～4岁回答上限")
	void shouldRejectFourSentences() {
		AnswerSentenceValidationResult result = validator.validate(
			"小狗会叫。小猫会喵。小鸟会唱歌。小鱼会游泳。",
			POLICY
		);

		assertEquals(4, result.actualSentences());
		assertFalse(result.isWithinRange());
	}

	@Test
	@DisplayName("[AGE34-SENTENCE-004] 连续的问号和感叹号只应结束一句")
	void shouldTreatConsecutiveTerminatorsAsOneSentence() {
		AnswerSentenceValidationResult result = validator.validate("真的吗？！", POLICY);

		assertEquals(1, result.actualSentences());
		assertTrue(result.isWithinRange());
	}

	@Test
	@DisplayName("[AGE34-SENTENCE-005] 句末结束引号不应被识别为新的句子")
	void shouldIgnoreClosingQuoteAfterTerminator() {
		AnswerSentenceValidationResult result = validator.validate("“小狗睡着了。”", POLICY);

		assertEquals(1, result.actualSentences());
		assertTrue(result.isWithinRange());
	}

	@Test
	@DisplayName("[AGE34-SENTENCE-006] 纯空白和标点没有实际内容，应识别为零句并拒绝")
	void shouldRejectWhitespaceAndPunctuationOnlyAnswer() {
		AnswerSentenceValidationResult result = validator.validate("  ，……！\n", POLICY);

		assertEquals(0, result.actualSentences());
		assertFalse(result.isWithinRange());
	}

	@Test
	@DisplayName("[AGE34-SENTENCE-007] 换行应结束上一句，三个无标点文本行应识别为三句")
	void shouldTreatLineBreaksAsSentenceBoundaries() {
		AnswerSentenceValidationResult result = validator.validate(
			"小狗在跑\n小猫在跳\n小鸟在飞",
			POLICY
		);

		assertEquals(3, result.actualSentences());
		assertTrue(result.isWithinRange());
	}

	@Test
	@DisplayName("[AGE34-SENTENCE-008] emoji属于实际内容，单个emoji应识别为一句")
	void shouldTreatEmojiAsMeaningfulContent() {
		AnswerSentenceValidationResult result = validator.validate("😀", POLICY);

		assertEquals(1, result.actualSentences());
		assertTrue(result.isWithinRange());
	}

	@Test
	@DisplayName("[AGE34-SENTENCE-009] 回答为空引用时应明确拒绝，不能当作零句")
	void shouldRejectNullAnswer() {
		assertThrows(NullPointerException.class, () -> validator.validate(null, POLICY));
	}
}
