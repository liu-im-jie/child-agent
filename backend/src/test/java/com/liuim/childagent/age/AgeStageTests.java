package com.liuim.childagent.age;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("3～4岁月龄阶段边界")
class AgeStageTests {

	@ParameterizedTest(name = "月龄 {0} 应属于 [36, 48) 阶段")
	@ValueSource(ints = { 36, 37, 47 })
	void shouldContainSupportedThreeToFourAgeInMonths(int ageInMonths) {
		assertTrue(AgeStage.AGE_3_TO_4.contains(ageInMonths));
	}

	@ParameterizedTest(name = "月龄 {0} 不应属于 [36, 48) 阶段")
	@ValueSource(ints = { 0, 35, 48, 72 })
	void shouldNotContainAgeOutsideThreeToFourStage(int ageInMonths) {
		assertFalse(AgeStage.AGE_3_TO_4.contains(ageInMonths));
	}

	@ParameterizedTest(name = "月龄 {0} 应解析为3～4岁阶段")
	@ValueSource(ints = { 36, 47 })
	void shouldResolveSupportedAgeInMonths(int ageInMonths) {
		assertEquals(Optional.of(AgeStage.AGE_3_TO_4), AgeStage.findByAgeInMonths(ageInMonths));
	}

	@ParameterizedTest(name = "暂未支持的月龄 {0} 应返回空结果")
	@ValueSource(ints = { 0, 35, 48, 72 })
	void shouldReturnEmptyForValidButUnsupportedAgeInMonths(int ageInMonths) {
		assertEquals(Optional.empty(), AgeStage.findByAgeInMonths(ageInMonths));
	}

	@Test
	@DisplayName("负数月龄属于非法输入，应明确拒绝")
	void shouldRejectNegativeAgeInMonths() {
		assertThrows(IllegalArgumentException.class, () -> AgeStage.AGE_3_TO_4.contains(-1));
		assertThrows(IllegalArgumentException.class, () -> AgeStage.findByAgeInMonths(-1));
	}
}
