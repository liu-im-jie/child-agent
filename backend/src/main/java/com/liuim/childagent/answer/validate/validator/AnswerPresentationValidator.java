package com.liuim.childagent.answer.validate.validator;

import com.liuim.childagent.answer.AgeAnswerPolicy;
import com.liuim.childagent.answer.validate.result.AnswerPresentationValidationResult;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Detects deterministic presentation structures that are unsuitable for an
 * age-adapted answer. It does not infer writing style or semantic complexity.
 */
public final class AnswerPresentationValidator {

	/**
	 * 识别必须出现在行首的 Markdown 块级标记，包括标题、引用、无序列表、
	 * 阿拉伯数字有序列表和代码块。例如 {@code # 标题}、{@code - 项目}、
	 * {@code 1. 项目} 和三个反引号。行首允许最多三个空白字符，与常见
	 * Markdown 解析器的缩进规则保持一致。
	 */
	private static final Pattern MARKDOWN_BLOCK_PATTERN = Pattern.compile(
		"(?m)^[ \\t]{0,3}(?:#{1,6}(?:[ \\t]+|$)|>[ \\t]+|[-+*][ \\t]+|\\d+[.)][ \\t]+|`{3,}|~{3,})"
	);

	/**
	 * 识别由一对反引号包围的行内代码，例如 {@code `小狗`}。
	 * 中间内容不得跨行，代码块由 {@link #MARKDOWN_BLOCK_PATTERN} 处理。
	 */
	private static final Pattern MARKDOWN_INLINE_CODE_PATTERN = Pattern.compile(
		"`[^`\\r\\n]+`"
	);

	/**
	 * 识别使用一对或两对星号、下划线包围的强调内容，例如
	 * {@code *小狗*}、{@code **小狗**}。首尾内容必须是非空白字符，
	 * 并避免把更长的连续星号或下划线拆成一个较短标记。
	 */
	private static final Pattern MARKDOWN_EMPHASIS_PATTERN = Pattern.compile(
		"(?<![*_])([*_]{1,2})(?=\\S)[^\\r\\n]*?\\S\\1(?![*_])"
	);

	/**
	 * 识别 Markdown 链接和图片，例如 {@code [小狗](地址)} 和
	 * {@code ![小狗](图片地址)}。链接文字和地址均限制在同一行，
	 * 当前规则不尝试解析嵌套括号。
	 */
	private static final Pattern MARKDOWN_LINK_PATTERN = Pattern.compile(
		"!?\\[[^]\\r\\n]+]\\([^()\\r\\n]+\\)"
	);

	/**
	 * 识别整行由三个及以上减号、星号或下划线组成的 Markdown 分隔线，
	 * 标记之间允许有空格，例如 {@code ---} 或 {@code * * *}。
	 */
	private static final Pattern MARKDOWN_HORIZONTAL_RULE_PATTERN = Pattern.compile(
		"(?m)^[ \\t]{0,3}(?:[-*_][ \\t]*){3,}$"
	);

	/**
	 * 识别 Markdown 表格的列格式分隔行，例如 {@code | --- | :---: |}。
	 * 每列至少包含三个减号，可使用冒号表示对齐方式，首尾竖线可省略。
	 */
	private static final Pattern MARKDOWN_TABLE_SEPARATOR_PATTERN = Pattern.compile(
		"^\\s*\\|?\\s*:?-{3,}:?\\s*(?:\\|\\s*:?-{3,}:?\\s*)+\\|?\\s*$"
	);

	/**
	 * 识别行首的单级编号项目，支持 {@code 1.}、{@code 一、}、
	 * {@code (1)}、{@code （一）} 和 {@code ①} 等常见形式。
	 * 该正则只负责识别一行；两行及以上才由业务规则判定为复杂编号。
	 */
	private static final Pattern NUMBERED_LINE_PATTERN = Pattern.compile(
		"^\\s*(?:(?:\\d{1,2}|[一二三四五六七八九十]{1,3})[.．、)]"
			+ "|[（(](?:\\d{1,2}|[一二三四五六七八九十]{1,3})[）)]|[①-⑳])\\s*\\S.*$"
	);

	/**
	 * 识别行首的多级阿拉伯数字编号，例如 {@code 1.1 小狗} 或
	 * {@code 2.1.3 小猫}。编号后必须有空白，因此 {@code 1.2米长}
	 * 这类普通小数表达不会被当成多级编号。
	 */
	private static final Pattern MULTI_LEVEL_NUMBER_PATTERN = Pattern.compile(
		"^\\s*\\d{1,2}(?:\\.\\d{1,2})+[.．、)]?\\s+\\S.*$"
	);

	public AnswerPresentationValidationResult validate(String answer, AgeAnswerPolicy policy) {
		Objects.requireNonNull(answer, "Answer must not be null");
		Objects.requireNonNull(policy, "Age answer policy must not be null");

		return switch (policy) {
			case AGE_3_TO_4 -> new AnswerPresentationValidationResult(
				hasMarkdownSyntax(answer),
				hasTableStructure(answer),
				hasComplexNumbering(answer)
			);
		};
	}

	private boolean hasMarkdownSyntax(String answer) {
		return MARKDOWN_BLOCK_PATTERN.matcher(answer).find()
			|| MARKDOWN_INLINE_CODE_PATTERN.matcher(answer).find()
			|| MARKDOWN_EMPHASIS_PATTERN.matcher(answer).find()
			|| MARKDOWN_LINK_PATTERN.matcher(answer).find()
			|| MARKDOWN_HORIZONTAL_RULE_PATTERN.matcher(answer).find();
	}

	private boolean hasTableStructure(String answer) {
		int tableRowCount = 0;

		for (String line : answer.split("\\R", -1)) {
			if (MARKDOWN_TABLE_SEPARATOR_PATTERN.matcher(line).matches()) {
				return true;
			}
			if (isTableRow(line)) {
				tableRowCount++;
			}
		}

		return tableRowCount >= 2;
	}

	private boolean isTableRow(String line) {
		String content = line.trim();
		if (content.startsWith("|")) {
			content = content.substring(1);
		}
		if (content.endsWith("|")) {
			content = content.substring(0, content.length() - 1);
		}

		String[] cells = content.split("\\|", -1);
		if (cells.length < 2) {
			return false;
		}

		int nonBlankCells = 0;
		for (String cell : cells) {
			if (!cell.isBlank()) {
				nonBlankCells++;
			}
		}
		return nonBlankCells >= 2;
	}

	private boolean hasComplexNumbering(String answer) {
		int numberedLineCount = 0;

		for (String line : answer.split("\\R", -1)) {
			if (MULTI_LEVEL_NUMBER_PATTERN.matcher(line).matches()) {
				return true;
			}
			if (NUMBERED_LINE_PATTERN.matcher(line).matches()) {
				numberedLineCount++;
			}
		}

		return numberedLineCount >= 2;
	}
}
