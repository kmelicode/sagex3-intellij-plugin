package com.kmelicode.fourgl.editor;

import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.HighlighterColors;
import com.intellij.openapi.editor.colors.EditorColorsManager;
import com.intellij.openapi.editor.colors.EditorColorsScheme;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase;
import com.intellij.psi.tree.IElementType;
import com.intellij.ui.ColorUtil;
import com.kmelicode.fourgl.language.Sage4GLLexer;
import com.kmelicode.fourgl.language.Sage4GLTokenTypes;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public final class Sage4GLSyntaxHighlighter extends SyntaxHighlighterBase {
    public static final TextAttributesKey KEYWORD_1 = key("SAGE4GL.KEYWORD_1", "288CF0", Font.BOLD);
    public static final TextAttributesKey KEYWORD_2 = key("SAGE4GL.KEYWORD_2", "606060", Font.BOLD);
    public static final TextAttributesKey KEYWORD_3 = key("SAGE4GL.KEYWORD_3", "000000", Font.BOLD);
    public static final TextAttributesKey KEYWORD_4 = key("SAGE4GL.KEYWORD_4", "FFCE0D", Font.BOLD);
    public static final TextAttributesKey LINE_COMMENT = key("SAGE4GL.LINE_COMMENT", "4FD766", Font.ITALIC);
    public static final TextAttributesKey NUMBER = key("SAGE4GL.NUMBER", "FF8000", Font.BOLD | Font.ITALIC);
    public static final TextAttributesKey OPERATOR = key("SAGE4GL.OPERATOR", "7F7F7F", Font.BOLD);
    public static final TextAttributesKey SQUARE_BRACKET = key("SAGE4GL.SQUARE_BRACKET", "528CF8", Font.BOLD);
    public static final TextAttributesKey DOUBLE_QUOTED_STRING = key("SAGE4GL.DOUBLE_QUOTED_STRING", "000000", Font.PLAIN);
    public static final TextAttributesKey SINGLE_QUOTED_STRING = key("SAGE4GL.SINGLE_QUOTED_STRING", "000000", Font.PLAIN);

    public static final TextAttributesKey KEYWORD_1_DARK = key("SAGE4GL.KEYWORD_1_DARK", "5CA9FF", Font.BOLD);
    public static final TextAttributesKey KEYWORD_2_DARK = key("SAGE4GL.KEYWORD_2_DARK", "C0C0C0", Font.BOLD);
    public static final TextAttributesKey KEYWORD_3_DARK = key("SAGE4GL.KEYWORD_3_DARK", "E5E5E5", Font.BOLD);
    public static final TextAttributesKey KEYWORD_4_DARK = key("SAGE4GL.KEYWORD_4_DARK", "FFD84D", Font.BOLD);
    public static final TextAttributesKey LINE_COMMENT_DARK = key("SAGE4GL.LINE_COMMENT_DARK", "65D879", Font.ITALIC);
    public static final TextAttributesKey NUMBER_DARK = key("SAGE4GL.NUMBER_DARK", "FF9A4D", Font.BOLD | Font.ITALIC);
    public static final TextAttributesKey OPERATOR_DARK = key("SAGE4GL.OPERATOR_DARK", "A0A0A0", Font.BOLD);
    public static final TextAttributesKey SQUARE_BRACKET_DARK = key("SAGE4GL.SQUARE_BRACKET_DARK", "80A8FF", Font.BOLD);
    public static final TextAttributesKey DOUBLE_QUOTED_STRING_DARK = key("SAGE4GL.DOUBLE_QUOTED_STRING_DARK", "9CDCFE", Font.PLAIN);
    public static final TextAttributesKey SINGLE_QUOTED_STRING_DARK = key("SAGE4GL.SINGLE_QUOTED_STRING_DARK", "9CDCFE", Font.PLAIN);

    @Override
    public @NotNull Lexer getHighlightingLexer() {
        return new Sage4GLLexer();
    }

    @Override
    public @NotNull TextAttributesKey[] getTokenHighlights(IElementType tokenType) {
        boolean dark = isDarkTheme();
        if (tokenType == Sage4GLTokenTypes.KEYWORD_1) return pack(dark ? KEYWORD_1_DARK : KEYWORD_1);
        if (tokenType == Sage4GLTokenTypes.KEYWORD_2) return pack(dark ? KEYWORD_2_DARK : KEYWORD_2);
        if (tokenType == Sage4GLTokenTypes.KEYWORD_3) return pack(dark ? KEYWORD_3_DARK : KEYWORD_3);
        if (tokenType == Sage4GLTokenTypes.KEYWORD_4) return pack(dark ? KEYWORD_4_DARK : KEYWORD_4);
        if (tokenType == Sage4GLTokenTypes.LINE_COMMENT) return pack(dark ? LINE_COMMENT_DARK : LINE_COMMENT);
        if (tokenType == Sage4GLTokenTypes.NUMBER) return pack(dark ? NUMBER_DARK : NUMBER);
        if (tokenType == Sage4GLTokenTypes.OPERATOR
                || tokenType == Sage4GLTokenTypes.LEFT_PARENTHESIS
                || tokenType == Sage4GLTokenTypes.RIGHT_PARENTHESIS) {
            return pack(dark ? OPERATOR_DARK : OPERATOR);
        }
        if (tokenType == Sage4GLTokenTypes.LEFT_SQUARE_BRACKET
                || tokenType == Sage4GLTokenTypes.RIGHT_SQUARE_BRACKET) {
            return pack(dark ? SQUARE_BRACKET_DARK : SQUARE_BRACKET);
        }
        if (tokenType == Sage4GLTokenTypes.DOUBLE_QUOTED_STRING) return pack(dark ? DOUBLE_QUOTED_STRING_DARK : DOUBLE_QUOTED_STRING);
        if (tokenType == Sage4GLTokenTypes.SINGLE_QUOTED_STRING) return pack(dark ? SINGLE_QUOTED_STRING_DARK : SINGLE_QUOTED_STRING);
        if (tokenType == Sage4GLTokenTypes.IDENTIFIER) return pack(DefaultLanguageHighlighterColors.IDENTIFIER);
        return pack(HighlighterColors.TEXT);
    }

    private static boolean isDarkTheme() {
        EditorColorsManager manager = EditorColorsManager.getInstance();
        EditorColorsScheme scheme = manager.getActiveVisibleScheme();
        if (scheme == null) {
            scheme = manager.getGlobalScheme();
        }
        Color background = scheme.getDefaultBackground();
        return background != null && ColorUtil.isDark(background);
    }

    private static TextAttributesKey key(String externalName, String foreground, int fontType) {
        Color foregroundColor = Color.decode("#" + foreground);
        return TextAttributesKey.createTextAttributesKey(externalName,
                new com.intellij.openapi.editor.markup.TextAttributes(foregroundColor, null, null, null, fontType));
    }
}
