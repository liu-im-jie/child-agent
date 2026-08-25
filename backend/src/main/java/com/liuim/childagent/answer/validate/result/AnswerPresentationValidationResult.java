package com.liuim.childagent.answer.validate.result;

/**
 * Immutable result of checking presentation structures that are unsuitable for
 * the current age stage.
 *
 * @param hasMarkdownSyntax   是否包含标题、列表、强调、链接或代码等 Markdown 语法。
 * @param hasTableStructure   是否包含多行单元格或 Markdown 分隔行构成的表格结构。
 * @param hasComplexNumbering 是否包含两项以上的编号列表或单项多级编号。
 */
public record AnswerPresentationValidationResult(
	boolean hasMarkdownSyntax,
	boolean hasTableStructure,
	boolean hasComplexNumbering
) {

	/**
	 * Returns whether the answer contains none of the unsupported structures.
	 */
	public boolean isValid() {
		return !hasMarkdownSyntax && !hasTableStructure && !hasComplexNumbering;
	}
}
