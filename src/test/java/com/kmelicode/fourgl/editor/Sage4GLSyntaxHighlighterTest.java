package com.kmelicode.fourgl.editor;

import com.intellij.openapi.editor.colors.TextAttributesKey;
import org.junit.Test;

import java.awt.Color;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class Sage4GLSyntaxHighlighterTest {
    @Test
    public void syntaxAttributesDoNotPaintTokenBackgrounds() {
        TextAttributesKey[] keys = {
                Sage4GLSyntaxHighlighter.KEYWORD_1,
                Sage4GLSyntaxHighlighter.KEYWORD_2,
                Sage4GLSyntaxHighlighter.KEYWORD_3,
                Sage4GLSyntaxHighlighter.KEYWORD_4,
                Sage4GLSyntaxHighlighter.LINE_COMMENT,
                Sage4GLSyntaxHighlighter.NUMBER,
                Sage4GLSyntaxHighlighter.OPERATOR,
                Sage4GLSyntaxHighlighter.SQUARE_BRACKET,
                Sage4GLSyntaxHighlighter.DOUBLE_QUOTED_STRING,
                Sage4GLSyntaxHighlighter.SINGLE_QUOTED_STRING,
                Sage4GLSyntaxHighlighter.KEYWORD_1_DARK,
                Sage4GLSyntaxHighlighter.KEYWORD_2_DARK,
                Sage4GLSyntaxHighlighter.KEYWORD_3_DARK,
                Sage4GLSyntaxHighlighter.KEYWORD_4_DARK,
                Sage4GLSyntaxHighlighter.LINE_COMMENT_DARK,
                Sage4GLSyntaxHighlighter.NUMBER_DARK,
                Sage4GLSyntaxHighlighter.OPERATOR_DARK,
                Sage4GLSyntaxHighlighter.SQUARE_BRACKET_DARK,
                Sage4GLSyntaxHighlighter.DOUBLE_QUOTED_STRING_DARK,
                Sage4GLSyntaxHighlighter.SINGLE_QUOTED_STRING_DARK
        };

        for (TextAttributesKey key : keys) {
            assertNull(key.getExternalName(), key.getDefaultAttributes().getBackgroundColor());
        }
    }

    @Test
    public void darkDoubleQuotedStringsUseBrightForeground() {
        assertEquals(new Color(0x9C, 0xDC, 0xFE),
                Sage4GLSyntaxHighlighter.DOUBLE_QUOTED_STRING_DARK.getDefaultAttributes().getForegroundColor());
    }
}
