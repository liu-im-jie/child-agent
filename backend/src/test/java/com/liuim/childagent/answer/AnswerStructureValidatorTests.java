package com.liuim.childagent.answer;

import com.liuim.childagent.answer.validate.result.AnswerStructureValidationResult;
import com.liuim.childagent.answer.validate.validator.AnswerStructureValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("3～4岁回答结构统一校验")
class AnswerStructureValidatorTests {

	private static final AgeAnswerPolicy POLICY = AgeAnswerPolicy.AGE_3_TO_4;

	private final AnswerStructureValidator validator = new AnswerStructureValidator();

	@Test
	@DisplayName("[AGE34-STRUCTURE-001] 所有回答结构约束均符合时整体应通过")
	void shouldAcceptAnswerWhenAllStructureChecksPass() {
		AnswerStructureValidationResult result = validator.validate(
			"小狗会跑。你喜欢小狗吗？",
			POLICY,
			AnswerMode.STANDARD
		);

		assertTrue(result.lengthValidation().isWithinLimit());
		assertTrue(result.sentenceValidation().isWithinRange());
		assertTrue(result.questionValidation().isWithinLimit());
		assertTrue(result.presentationValidation().isValid());
		assertTrue(result.bracketValidation().isValid());
		assertTrue(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-002] 仅字符数超过普通回答上限时整体应拒绝并保留其他校验结果")
	void shouldRejectAnswerWhenOnlyLengthExceedsLimit() {
		AnswerStructureValidationResult result = validator.validate(
			"小".repeat(80) + "。",
			POLICY,
			AnswerMode.STANDARD
		);

		assertEquals(81, result.lengthValidation().actualCharacters());
		assertFalse(result.lengthValidation().isWithinLimit());
		assertTrue(result.sentenceValidation().isWithinRange());
		assertTrue(result.questionValidation().isWithinLimit());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-003] 仅句子数量超过三句上限时整体应拒绝")
	void shouldRejectAnswerWhenOnlySentenceCountExceedsLimit() {
		AnswerStructureValidationResult result = validator.validate(
			"一。二。三。四。",
			POLICY,
			AnswerMode.STANDARD
		);

		assertTrue(result.lengthValidation().isWithinLimit());
		assertEquals(4, result.sentenceValidation().actualSentences());
		assertFalse(result.sentenceValidation().isWithinRange());
		assertTrue(result.questionValidation().isWithinLimit());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-004] 仅问题数量超过一个上限时整体应拒绝")
	void shouldRejectAnswerWhenOnlyQuestionCountExceedsLimit() {
		AnswerStructureValidationResult result = validator.validate(
			"你喜欢小狗吗？你喜欢小猫吗？",
			POLICY,
			AnswerMode.STANDARD
		);

		assertTrue(result.lengthValidation().isWithinLimit());
		assertTrue(result.sentenceValidation().isWithinRange());
		assertEquals(2, result.questionValidation().actualQuestions());
		assertFalse(result.questionValidation().isWithinLimit());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-005] 安全引导应使用120字符上限并通过超过普通上限的回答")
	void shouldApplySafetyGuidanceCharacterLimit() {
		AnswerStructureValidationResult result = validator.validate(
			"安".repeat(100) + "。",
			POLICY,
			AnswerMode.SAFETY_GUIDANCE
		);

		assertEquals(101, result.lengthValidation().actualCharacters());
		assertEquals(120, result.lengthValidation().maxCharacters());
		assertTrue(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-006] 回答为空引用时统一入口应立即拒绝")
	void shouldRejectNullAnswer() {
		assertThrows(
			NullPointerException.class,
			() -> validator.validate(null, POLICY, AnswerMode.STANDARD)
		);
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-007] 年龄回答策略为空时统一入口应立即拒绝")
	void shouldRejectNullPolicy() {
		assertThrows(
			NullPointerException.class,
			() -> validator.validate("小狗会跑。", null, AnswerMode.STANDARD)
		);
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-008] 回答模式为空时统一入口应立即拒绝")
	void shouldRejectNullAnswerMode() {
		assertThrows(
			NullPointerException.class,
			() -> validator.validate("小狗会跑。", POLICY, null)
		);
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-009] 其他结构约束通过但出现Markdown时整体仍应拒绝")
	void shouldRejectAnswerWhenPresentationCheckFails() {
		AnswerStructureValidationResult result = validator.validate(
			"**小狗会跑。**",
			POLICY,
			AnswerMode.STANDARD
		);

		assertTrue(result.lengthValidation().isWithinLimit());
		assertTrue(result.sentenceValidation().isWithinRange());
		assertTrue(result.questionValidation().isWithinLimit());
		assertFalse(result.presentationValidation().isValid());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-STRUCTURE-010] 其他结构约束通过但括号发生嵌套时整体仍应拒绝")
	void shouldRejectAnswerWhenBracketCheckFails() {
		AnswerStructureValidationResult result = validator.validate(
			"小狗（黄色（很亮））会跑。",
			POLICY,
			AnswerMode.STANDARD
		);

		assertTrue(result.lengthValidation().isWithinLimit());
		assertTrue(result.sentenceValidation().isWithinRange());
		assertTrue(result.questionValidation().isWithinLimit());
		assertTrue(result.presentationValidation().isValid());
		assertFalse(result.bracketValidation().isValid());
		assertFalse(result.isValid());
	}
}
