package com.kmelicode.fourgl.language;

import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.*;
import static org.junit.Assert.assertEquals;

public class Sage4GLLexerTest {
    @Test
    public void tokenizesConfiguredWordsCommentsStringsNumbersAndOperators() {
        assertTokens("When Infbox 42 # note\n\"ok\" (other)",
                KEYWORD_1, TokenType.WHITE_SPACE,
                KEYWORD_4, TokenType.WHITE_SPACE,
                NUMBER, TokenType.WHITE_SPACE,
                LINE_COMMENT, TokenType.WHITE_SPACE,
                DOUBLE_QUOTED_STRING, TokenType.WHITE_SPACE,
                LEFT_PARENTHESIS, IDENTIFIER, RIGHT_PARENTHESIS);
    }

    @Test
    public void recognizesStringsOnlyWhenClosedByTheMatchingQuote() {
        assertTokens("\"double\" 'single' \"\"",
                DOUBLE_QUOTED_STRING, TokenType.WHITE_SPACE,
                SINGLE_QUOTED_STRING, TokenType.WHITE_SPACE,
                DOUBLE_QUOTED_STRING);
        assertTokens("\"unterminated", OTHER);
        assertTokens("'unterminated", OTHER);
        assertTokens("\"mismatched ' quote", OTHER);
    }

    @Test
    public void doesNotTreatApostrophesInsideWordsAsStringDelimiters() {
        assertTokens("l'utilisateur n'est pas d'accord",
                IDENTIFIER, OTHER, IDENTIFIER, TokenType.WHITE_SPACE,
                IDENTIFIER, OTHER, IDENTIFIER, TokenType.WHITE_SPACE,
                IDENTIFIER, TokenType.WHITE_SPACE,
                IDENTIFIER, OTHER, IDENTIFIER);
    }

    @Test
    public void preservesCaseSensitiveKeywordMatchingAndKeywordGroups() {
        assertTokens("When when Return Subprog If",
                KEYWORD_1, TokenType.WHITE_SPACE,
                IDENTIFIER, TokenType.WHITE_SPACE,
                KEYWORD_2, TokenType.WHITE_SPACE,
                KEYWORD_2, TokenType.WHITE_SPACE,
                KEYWORD_3);
    }

    @Test
    public void recognizesAdditionalSageKeywordsAndDoubleDollarBuiltins() {
        assertTokens("Writeb NewInstance format$$ DATE$$",
                KEYWORD_3, TokenType.WHITE_SPACE,
                KEYWORD_4, TokenType.WHITE_SPACE,
                KEYWORD_4, TokenType.WHITE_SPACE,
                KEYWORD_4);
    }

    @Test
    public void highlightsWithAsKeyword4AfterSetlobOnTheSameLine() {
        assertTokens("Setlob [F:XXX]CLOB With [L]TEXT(0..49)",
                KEYWORD_4, TokenType.WHITE_SPACE,
                LEFT_SQUARE_BRACKET, IDENTIFIER, OPERATOR, IDENTIFIER, RIGHT_SQUARE_BRACKET, IDENTIFIER,
                TokenType.WHITE_SPACE, KEYWORD_4, TokenType.WHITE_SPACE,
                LEFT_SQUARE_BRACKET, IDENTIFIER, RIGHT_SQUARE_BRACKET, IDENTIFIER, LEFT_PARENTHESIS,
                NUMBER, OTHER, OTHER, NUMBER, RIGHT_PARENTHESIS);
    }

    @Test
    public void highlightsWithOnlyWithinSetlobStatement() {
        assertTokens("Setlob value With target\nWith another",
                KEYWORD_4, TokenType.WHITE_SPACE, IDENTIFIER, TokenType.WHITE_SPACE,
                KEYWORD_4, TokenType.WHITE_SPACE, IDENTIFIER, TokenType.WHITE_SPACE,
                KEYWORD_3, TokenType.WHITE_SPACE, IDENTIFIER);
    }

    @Test
    public void highlightsWithForSetlobAssignmentsInBothOperandOrders() {
        String source = "# Assign all lines of a clob to TEXT\n"
                + "Local Char TEXT (250)(1..100)\n"
                + "Setlob TEXT With [F:MYT]CLOB\n"
                + "# Assign only the second line of a clob to TEXT\n"
                + "Local Char TEXT (250)(1..100)\n"
                + "Setlob TEXT(2) With [F:MYT]CLOB\n"
                + "# Assign all lines of TEXT to a clob\n"
                + "Local Char TEXTE (250)(1..100)\n"
                + "Setlob [F:MYT]CLOB With TEXT(1..100)\n";

        assertEquals(List.of(KEYWORD_4, KEYWORD_4, KEYWORD_4), tokenTypesForWord(source, "With"));
    }

    @Test
    public void recognizesCrLfAsOneWhitespaceToken() {
        Sage4GLLexer lexer = new Sage4GLLexer();
        lexer.start("First\r\nSecond");

        assertEquals(KEYWORD_4, lexer.getTokenType());
        lexer.advance();
        assertEquals(TokenType.WHITE_SPACE, lexer.getTokenType());
        assertEquals(5, lexer.getTokenStart());
        assertEquals(7, lexer.getTokenEnd());
        lexer.advance();
        assertEquals(IDENTIFIER, lexer.getTokenType());
    }

    private static void assertTokens(String source, IElementType... expected) {
        Sage4GLLexer lexer = new Sage4GLLexer();
        lexer.start(source);
        List<IElementType> actual = new ArrayList<>();
        while (lexer.getTokenType() != null) {
            actual.add(lexer.getTokenType());
            lexer.advance();
        }
        assertEquals(List.of(expected), actual);
    }

    private static List<IElementType> tokenTypesForWord(String source, String word) {
        Sage4GLLexer lexer = new Sage4GLLexer();
        lexer.start(source);
        List<IElementType> actual = new ArrayList<>();
        while (lexer.getTokenType() != null) {
            String tokenText = lexer.getBufferSequence()
                    .subSequence(lexer.getTokenStart(), lexer.getTokenEnd()).toString();
            if (tokenText.equalsIgnoreCase(word)) {
                actual.add(lexer.getTokenType());
            }
            lexer.advance();
        }
        return actual;
    }
}
