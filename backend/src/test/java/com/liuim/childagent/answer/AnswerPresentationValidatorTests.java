package com.liuim.childagent.answer;

import com.liuim.childagent.answer.validate.result.AnswerPresentationValidationResult;
import com.liuim.childagent.answer.validate.validator.AnswerPresentationValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("3～4岁回答排版结构校验")
class AnswerPresentationValidatorTests {

	private static final AgeAnswerPolicy POLICY = AgeAnswerPolicy.AGE_3_TO_4;

	private final AnswerPresentationValidator validator = new AnswerPresentationValidator();

	@Test
	@DisplayName("[AGE34-PRESENTATION-001] 普通短句没有特殊排版结构时应通过")
	void shouldAcceptPlainShortSentences() {
		AnswerPresentationValidationResult result = validator.validate(
			"小狗会跑。小猫会跳。",
			POLICY
		);

		assertFalse(result.hasMarkdownSyntax());
		assertFalse(result.hasTableStructure());
		assertFalse(result.hasComplexNumbering());
		assertTrue(result.isValid());
	}

	@ParameterizedTest(name = "[AGE34-PRESENTATION-002] Markdown示例 {index}：{0}")
	@ValueSource(strings = {
		"# 小狗",
		"- 小狗",
		"**小狗**",
		"`小狗`",
		"[小狗](https://example.com)",
		"1. 小狗"
	})
	void shouldRejectMarkdownSyntax(String answer) {
		AnswerPresentationValidationResult result = validator.validate(answer, POLICY);

		assertTrue(result.hasMarkdownSyntax());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-PRESENTATION-003] 连续两行包含两个单元格时应识别为表格结构")
	void shouldRejectMultipleTableRows() {
		AnswerPresentationValidationResult result = validator.validate(
			"动物 | 声音\n小狗 | 汪汪",
			POLICY
		);

		assertTrue(result.hasTableStructure());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-PRESENTATION-004] Markdown表格分隔行即使单独出现也应识别为表格结构")
	void shouldRejectMarkdownTableSeparator() {
		AnswerPresentationValidationResult result = validator.validate("| --- | --- |", POLICY);

		assertTrue(result.hasTableStructure());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-PRESENTATION-005] 两项中文编号列表属于复杂编号，应拒绝")
	void shouldRejectMultipleNumberedItems() {
		AnswerPresentationValidationResult result = validator.validate(
			"一、小狗会跑\n二、小猫会跳",
			POLICY
		);

		assertTrue(result.hasComplexNumbering());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-PRESENTATION-006] 单项多级编号本身属于复杂编号，应拒绝")
	void shouldRejectSingleMultiLevelNumber() {
		AnswerPresentationValidationResult result = validator.validate("1.1 小狗会跑", POLICY);

		assertTrue(result.hasComplexNumbering());
		assertFalse(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-PRESENTATION-007] 普通句子中的数量数字不是编号结构，不应误判")
	void shouldAcceptDigitsInsidePlainSentences() {
		AnswerPresentationValidationResult result = validator.validate(
			"我有1只小狗。它有4条腿。",
			POLICY
		);

		assertFalse(result.hasMarkdownSyntax());
		assertFalse(result.hasComplexNumbering());
		assertTrue(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-PRESENTATION-008] 单行中的竖线没有形成多行表格，不应误判")
	void shouldAcceptSingleLineContainingVerticalBar() {
		AnswerPresentationValidationResult result = validator.validate(
			"小狗 | 小猫都是动物。",
			POLICY
		);

		assertFalse(result.hasTableStructure());
		assertTrue(result.isValid());
	}

	@Test
	@DisplayName("[AGE34-PRESENTATION-009] 回答为空引用时应明确拒绝")
	void shouldRejectNullAnswer() {
		assertThrows(NullPointerException.class, () -> validator.validate(null, POLICY));
	}

	@Test
	@DisplayName("[AGE34-PRESENTATION-010] 年龄回答策略为空时应明确拒绝")
	void shouldRejectNullPolicy() {
		assertThrows(NullPointerException.class, () -> validator.validate("小狗会跑。", null));
	}
}
