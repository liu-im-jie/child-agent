package com.liuim.childagent.answer;

import com.liuim.childagent.answer.validate.result.AnswerBracketValidationResult;
import com.liuim.childagent.answer.validate.validator.AnswerBracketValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("3～4岁回答括号结构校验")
class AnswerBracketValidatorTests {

	private static final AgeAnswerPolicy POLICY = AgeAnswerPolicy.AGE_3_TO_4;

	private final AnswerBracketValidator validator = new AnswerBracketValidator();

	@Test
	@DisplayName("[AGE34-BRACKET-001] 没有括号时深度为0且应通过")
	void shouldAcceptAnswerWithoutBrackets() {
		AnswerBracketValidationResult result = validator.validate("小狗会跑。", POLICY);

		assertEquals(0, result.actualMaxNestingDepth());
		assertEquals(1, result.maxAllowedNestingDepth());
		assertTrue(result.bracketsBalanced());
		assertTrue(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-BRACKET-002] 一组完整的中文单层括号应通过")
	void shouldAcceptSingleChineseBracketPair() {
		AnswerBracketValidationResult result = validator.validate("小狗（黄色的）会跑。", POLICY);

		assertEquals(1, result.actualMaxNestingDepth());
		assertTrue(result.bracketsBalanced());
		assertTrue(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-BRACKET-003] 多组不同类型括号并列但不嵌套时应通过")
	void shouldAcceptSequentialBracketPairs() {
		AnswerBracketValidationResult result = validator.validate(
			"小狗（黄色）会跑，小猫[白色]会跳，小鸟【蓝色】会飞，小鱼{红色}会游。",
			POLICY
		);

		assertEquals(1, result.actualMaxNestingDepth());
		assertTrue(result.bracketsBalanced());
		assertTrue(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-BRACKET-004] 中文括号内嵌套英文方括号时深度为2，应拒绝")
	void shouldRejectMixedNestedBrackets() {
		AnswerBracketValidationResult result = validator.validate("小狗（黄色[很亮]）会跑。", POLICY);

		assertEquals(2, result.actualMaxNestingDepth());
		assertTrue(result.bracketsBalanced());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-BRACKET-005] 同类型中文括号发生嵌套时深度为2，应拒绝")
	void shouldRejectSameTypeNestedBrackets() {
		AnswerBracketValidationResult result = validator.validate("小狗（黄色（很亮））会跑。", POLICY);

		assertEquals(2, result.actualMaxNestingDepth());
		assertTrue(result.bracketsBalanced());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-BRACKET-006] 左括号没有闭合时括号不完整，应拒绝")
	void shouldRejectUnclosedOpeningBracket() {
		AnswerBracketValidationResult result = validator.validate("小狗（黄色的会跑。", POLICY);

		assertEquals(1, result.actualMaxNestingDepth());
		assertFalse(result.bracketsBalanced());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-BRACKET-007] 没有左括号的孤立右括号应拒绝")
	void shouldRejectIsolatedClosingBracket() {
		AnswerBracketValidationResult result = validator.validate("小狗黄色的）会跑。", POLICY);

		assertEquals(0, result.actualMaxNestingDepth());
		assertFalse(result.bracketsBalanced());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-BRACKET-008] 中文左括号与英文右括号类型不匹配时应拒绝")
	void shouldRejectMismatchedBracketTypes() {
		AnswerBracketValidationResult result = validator.validate("小狗（黄色的)会跑。", POLICY);

		assertEquals(1, result.actualMaxNestingDepth());
		assertFalse(result.bracketsBalanced());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-BRACKET-009] 回答为空引用时应明确拒绝")
	void shouldRejectNullAnswer() {
		assertThrows(NullPointerException.class, () -> validator.validate(null, POLICY));
	}

	@Test
	@DisplayName("[AGE34-BRACKET-010] 年龄回答策略为空时应明确拒绝")
	void shouldRejectNullPolicy() {
		assertThrows(NullPointerException.class, () -> validator.validate("小狗会跑。", null));
	}
}
