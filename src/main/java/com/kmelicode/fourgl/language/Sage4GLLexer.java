package com.kmelicode.fourgl.language;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.*;

public final class Sage4GLLexer extends LexerBase {
    private static final int INITIAL_STATE = 0;
    private static final int SETLOB_STATE = 1;
    private static final Map<String, IElementType> KEYWORDS = createKeywords();
    private static final String OPERATORS = "-!&()* ,/:;\\|+<=>";

    private CharSequence buffer = "";
    private int bufferEnd;
    private int tokenStart;
    private int tokenEnd;
    private int state;
    private int tokenState;
    private IElementType tokenType;
    private boolean stringClosed;

    @Override
    public void start(@NotNull CharSequence buffer, int startOffset, int endOffset, int initialState) {
        this.buffer = buffer;
        this.bufferEnd = endOffset;
        this.tokenStart = startOffset;
        this.tokenEnd = startOffset;
        this.state = initialState;
        advance();
    }

    @Override
    public int getState() {
        return tokenState;
    }

    @Override
    public @Nullable IElementType getTokenType() {
        return tokenType;
    }

    @Override
    public int getTokenStart() {
        return tokenStart;
    }

    @Override
    public int getTokenEnd() {
        return tokenEnd;
    }

    @Override
    public void advance() {
        tokenStart = tokenEnd;
        tokenState = state;
        if (tokenStart >= bufferEnd) {
            tokenType = null;
            return;
        }

        char current = buffer.charAt(tokenStart);
        if (current == '\r' || current == '\n') {
            tokenEnd = tokenStart + 1;
            if (current == '\r' && tokenEnd < bufferEnd && buffer.charAt(tokenEnd) == '\n') {
                tokenEnd++;
            }
            state = INITIAL_STATE;
            tokenType = TokenType.WHITE_SPACE;
            return;
        }

        if (Character.isWhitespace(current)) {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < bufferEnd && Character.isWhitespace(buffer.charAt(tokenEnd))
                    && buffer.charAt(tokenEnd) != '\r' && buffer.charAt(tokenEnd) != '\n') {
                tokenEnd++;
            }
            tokenType = TokenType.WHITE_SPACE;
            return;
        }

        if (current == '#') {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < bufferEnd && buffer.charAt(tokenEnd) != '\n' && buffer.charAt(tokenEnd) != '\r') {
                tokenEnd++;
            }
            tokenType = LINE_COMMENT;
            return;
        }

        if (current == '"' || current == '\'') {
            if (current == '\'' && tokenStart > 0 && isWordCharacter(buffer.charAt(tokenStart - 1))) {
                tokenEnd = tokenStart + 1;
                tokenType = OTHER;
                return;
            }
            tokenEnd = scanString(tokenStart, current);
            tokenType = stringClosed
                    ? current == '"' ? DOUBLE_QUOTED_STRING : SINGLE_QUOTED_STRING
                    : OTHER;
            return;
        }

        if (Character.isDigit(current)) {
            tokenEnd = scanNumber(tokenStart);
            tokenType = NUMBER;
            return;
        }

        if (Character.isLetter(current) || current == '_') {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < bufferEnd) {
                char next = buffer.charAt(tokenEnd);
                if (!Character.isLetterOrDigit(next) && next != '_') {
                    break;
                }
                tokenEnd++;
            }
            while (tokenEnd < bufferEnd && buffer.charAt(tokenEnd) == '$') {
                tokenEnd++;
            }
            String word = buffer.subSequence(tokenStart, tokenEnd).toString();
            if (state == SETLOB_STATE && word.equalsIgnoreCase("With")) {
                tokenType = KEYWORD_4;
                state = INITIAL_STATE;
            } else {
                tokenType = KEYWORDS.getOrDefault(word, IDENTIFIER);
                if (word.equalsIgnoreCase("Setlob")) {
                    state = SETLOB_STATE;
                }
            }
            return;
        }

        tokenEnd = tokenStart + 1;
        if (current == ';') {
            state = INITIAL_STATE;
        }
        if (current == '$') {
            tokenType = KEYWORDS.getOrDefault("$", IDENTIFIER);
        } else if (current == '(') {
            tokenType = LEFT_PARENTHESIS;
        } else if (current == ')') {
            tokenType = RIGHT_PARENTHESIS;
        } else if (current == '[') {
            tokenType = LEFT_SQUARE_BRACKET;
        } else if (current == ']') {
            tokenType = RIGHT_SQUARE_BRACKET;
        } else if (OPERATORS.indexOf(current) >= 0) {
            tokenType = OPERATOR;
        } else {
            tokenType = OTHER;
        }
    }

    @Override
    public @NotNull CharSequence getBufferSequence() {
        return buffer;
    }

    @Override
    public int getBufferEnd() {
        return bufferEnd;
    }

    public static @Nullable String keywordWithCanonicalCase(@NotNull String word) {
        String match = null;
        for (String keyword : KEYWORDS.keySet()) {
            if (!keyword.equalsIgnoreCase(word) || !isTitleCaseKeyword(keyword)) {
                continue;
            }
            if (match != null && !match.equals(keyword)) {
                return null;
            }
            match = keyword;
        }
        return match;
    }

    private static boolean isTitleCaseKeyword(String keyword) {
        if (keyword.isEmpty() || !Character.isUpperCase(keyword.charAt(0))) {
            return false;
        }
        for (int i = 1; i < keyword.length(); i++) {
            if (Character.isLetter(keyword.charAt(i)) && !Character.isLowerCase(keyword.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private int scanString(int start, char quote) {
        int offset = start + 1;
        stringClosed = false;
        while (offset < bufferEnd) {
            char current = buffer.charAt(offset);
            if (current == '\n' || current == '\r') {
                break;
            }
            if (current == '\\' && offset + 1 < bufferEnd && buffer.charAt(offset + 1) == quote) {
                offset += 2;
                continue;
            }
            if (current == quote) {
                if (offset + 1 < bufferEnd && buffer.charAt(offset + 1) == quote) {
                    offset += 2;
                    continue;
                }
                offset++;
                stringClosed = true;
                break;
            }
            offset++;
        }
        return offset;
    }

    private static boolean isWordCharacter(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '$';
    }

    private int scanNumber(int start) {
        int offset = start + 1;
        while (offset < bufferEnd && Character.isDigit(buffer.charAt(offset))) {
            offset++;
        }
        if (offset + 1 < bufferEnd && buffer.charAt(offset) == '.' && Character.isDigit(buffer.charAt(offset + 1))) {
            offset++;
            while (offset < bufferEnd && Character.isDigit(buffer.charAt(offset))) {
                offset++;
            }
        }
        if (offset < bufferEnd && (buffer.charAt(offset) == 'e' || buffer.charAt(offset) == 'E')) {
            int exponent = offset + 1;
            if (exponent < bufferEnd && (buffer.charAt(exponent) == '+' || buffer.charAt(exponent) == '-')) {
                exponent++;
            }
            int digitsStart = exponent;
            while (exponent < bufferEnd && Character.isDigit(buffer.charAt(exponent))) {
                exponent++;
            }
            if (exponent > digitsStart) {
                offset = exponent;
            }
        }
        return offset;
    }

    private static Map<String, IElementType> createKeywords() {
        Map<String, IElementType> words = new HashMap<>();
        addWords(words, KEYWORD_1, "When Gosub Goto Readlock Curr Variable Local Value Const File Default Diszo Grizo Affzo Actzo Effzo find Raz Filter Global Rdseq Chgstl");
        addWords(words, KEYWORD_2, "$ Return Subprog Funprog End IMPORTSIL EXPORTSIL");
        addWords(words, KEYWORD_3, "ACTION and As Asc Break By Call clalev Dela Delete Desc Disable Else Elsif Enable End Flush From int Key Kill Last Link Look mess or Order Read Rewrite Sleep Step Then To Update Where GESECRAN Case For While Repeat If Endcase Next Wend Until Endif Write Writeb Readseq Close Open Resume Alias With");
        addWords(words, KEYWORD_4, "AVERTIR OUINON Chgfmt Chgtzn Choose Coded Columns Commit COUIND COUZON CZ gdat$ date$ date$$ DATE$$ datesyst datetime$ datetime$$ DATETIME$$ time$ time$$ TIME$$ timestamp$ timestamp$$ TIMESTAMP$$ format$ format$$ FORMAT$$ num$ num$$ NUM$$ chr$ chr$$ CHR$$ string$ string$$ STRING$$ left$ left$$ LEFT$$ right$ right$$ RIGHT$$ mid$ mid$$ MID$$ seg$ seg$$ SEG$$ Errbox Execsql filinfo First Getseq Infbox Infimg Iomode Lock NBLIG Onerrgo Openi Openio Openo Openlog Putseq Rollback Seek Sized Sorta Titcol Titled Trbegin uniqid Unlock Using VALEUR varmode Wrnbox Wrseq b64Encode b64Decode ascii Report rptstat rptfile Addmen Additm reckey lockwait fmet func abs adxmac adxuid adxpid adxmother adxlog adxwrb adxifs adxirs adxium chr len instr val type evalue dim maxtab ctrans vireblc sigma sum max min mod round filpath nomap errn fstat mkstat AllocGroup FreeGroup FreeInstance NewInstance SetInstance Setlob");
        return Map.copyOf(words);
    }

    private static void addWords(Map<String, IElementType> words, IElementType tokenType, String values) {
        for (String value : values.split("\\s+")) {
            words.putIfAbsent(value, tokenType);
        }
    }
}
