package com.liuim.childagent.answer;

import com.liuim.childagent.age.AgeStage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("3～4岁回答基础约束")
class AgeAnswerPolicyTests {

	private static final AgeAnswerPolicy POLICY = AgeAnswerPolicy.AGE_3_TO_4;

	@Test
	@DisplayName("[AGE34-ANSWER-001] 3～4岁阶段应绑定唯一对应的回答策略")
	void shouldResolvePolicyForThreeToFourAgeStage() {
		assertEquals(Optional.of(POLICY), AgeAnswerPolicy.findByAgeStage(AgeStage.AGE_3_TO_4));
	}

	@Test
	@DisplayName("[AGE34-ANSWER-002] 普通回答应限制为1～3句话、最多80个字符和1个追问")
	void shouldApplyStandardAnswerLimits() {
		assertEquals(1, POLICY.getMinSentences());
		assertEquals(3, POLICY.getMaxSentences());
		assertEquals(80, POLICY.maxCharactersFor(AnswerMode.STANDARD));
		assertEquals(1, POLICY.getMaxFollowUpQuestions());
	}

	@Test
	@DisplayName("[AGE34-ANSWER-003] 安全引导应允许最多120个字符且不能短于普通回答上限")
	void shouldApplySafetyGuidanceCharacterLimit() {
		int standardLimit = POLICY.maxCharactersFor(AnswerMode.STANDARD);
		int safetyGuidanceLimit = POLICY.maxCharactersFor(AnswerMode.SAFETY_GUIDANCE);

		assertEquals(120, safetyGuidanceLimit);
		assertTrue(safetyGuidanceLimit >= standardLimit);
	}

	@Test
	@DisplayName("[AGE34-ANSWER-004] 未指定回答类型时应明确拒绝，不能猜测默认规则")
	void shouldRejectMissingAnswerMode() {
		assertThrows(NullPointerException.class, () -> POLICY.maxCharactersFor(null));
	}

	@Test
	@DisplayName("[AGE34-ANSWER-005] 未指定年龄阶段时应明确拒绝，不能猜测对应策略")
	void shouldRejectMissingAgeStage() {
		assertThrows(NullPointerException.class, () -> AgeAnswerPolicy.findByAgeStage(null));
	}
}
