package com.liuim.childagent.answer;

/**
 * The purpose of an answer determines which length limit applies.
 */
public enum AnswerMode {

	/** 普通知识和日常交流使用的回答模式。 */
	STANDARD,

	/** 需要完整表达安全动作时使用，允许比普通回答稍长。 */
	SAFETY_GUIDANCE
}
