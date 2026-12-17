package com.kmelicode.fourgl.language;

import com.intellij.psi.tree.IElementType;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IFileElementType;

public final class Sage4GLTokenTypes {
    public static final IFileElementType FILE = new IFileElementType(Sage4GLLanguage.INSTANCE);
    public static final IElementType LINE = new IElementType("LINE", Sage4GLLanguage.INSTANCE);
    public static final IElementType IDENTIFIER = new IElementType("IDENTIFIER", Sage4GLLanguage.INSTANCE);
    public static final IElementType KEYWORD_1 = new IElementType("KEYWORD_1", Sage4GLLanguage.INSTANCE);
    public static final IElementType KEYWORD_2 = new IElementType("KEYWORD_2", Sage4GLLanguage.INSTANCE);
    public static final IElementType KEYWORD_3 = new IElementType("KEYWORD_3", Sage4GLLanguage.INSTANCE);
    public static final IElementType KEYWORD_4 = new IElementType("KEYWORD_4", Sage4GLLanguage.INSTANCE);
    public static final IElementType LINE_COMMENT = new IElementType("LINE_COMMENT", Sage4GLLanguage.INSTANCE);
    public static final IElementType NUMBER = new IElementType("NUMBER", Sage4GLLanguage.INSTANCE);
    public static final IElementType OPERATOR = new IElementType("OPERATOR", Sage4GLLanguage.INSTANCE);
    public static final IElementType LEFT_PARENTHESIS = new IElementType("LEFT_PARENTHESIS", Sage4GLLanguage.INSTANCE);
    public static final IElementType RIGHT_PARENTHESIS = new IElementType("RIGHT_PARENTHESIS", Sage4GLLanguage.INSTANCE);
    public static final IElementType LEFT_SQUARE_BRACKET = new IElementType("LEFT_SQUARE_BRACKET", Sage4GLLanguage.INSTANCE);
    public static final IElementType RIGHT_SQUARE_BRACKET = new IElementType("RIGHT_SQUARE_BRACKET", Sage4GLLanguage.INSTANCE);
    public static final IElementType DOUBLE_QUOTED_STRING = new IElementType("DOUBLE_QUOTED_STRING", Sage4GLLanguage.INSTANCE);
    public static final IElementType SINGLE_QUOTED_STRING = new IElementType("SINGLE_QUOTED_STRING", Sage4GLLanguage.INSTANCE);
    public static final IElementType OTHER = new IElementType("OTHER", Sage4GLLanguage.INSTANCE);

    private Sage4GLTokenTypes() {
    }

    public static boolean isWhitespace(IElementType tokenType) {
        return tokenType == TokenType.WHITE_SPACE;
    }
}
