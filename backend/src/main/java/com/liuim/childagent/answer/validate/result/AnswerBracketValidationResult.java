package com.liuim.childagent.answer.validate.result;

/**
 * Immutable result of checking bracket balance and nesting depth.
 *
 * @param actualMaxNestingDepth  回答中实际出现的最大括号嵌套深度；没有括号时为0。
 * @param maxAllowedNestingDepth 当前年龄阶段允许的最大括号嵌套深度；3～4岁允许单层括号，因此为1。
 * @param bracketsBalanced       括号是否完整且类型匹配；存在缺失、孤立或交叉括号时为false。
 */
public record AnswerBracketValidationResult(
	int actualMaxNestingDepth,
	int maxAllowedNestingDepth,
	boolean bracketsBalanced
) {

	public AnswerBracketValidationResult {
		if (actualMaxNestingDepth < 0) {
			throw new IllegalArgumentException("Actual maximum nesting depth must not be negative");
		}
		if (maxAllowedNestingDepth < 0) {
			throw new IllegalArgumentException("Allowed maximum nesting depth must not be negative");
		}
	}

	/**
	 * Returns whether brackets are balanced and do not exceed the age limit.
	 */
	public boolean isValid() {
		return bracketsBalanced && actualMaxNestingDepth <= maxAllowedNestingDepth;
	}
}
