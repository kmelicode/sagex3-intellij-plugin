package com.kmelicode.fourgl.editor;

import com.intellij.codeInsight.editorActions.TypedHandlerDelegate;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;

import com.kmelicode.fourgl.language.Sage4GLLanguage;
import com.kmelicode.fourgl.language.Sage4GLLexer;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.*;

public final class Sage4GLTypedHandler extends TypedHandlerDelegate {
    @Override
    public @NotNull Result charTyped(char c, @NotNull Project project, @NotNull Editor editor, @NotNull PsiFile file) {
        if (file.getLanguage() != Sage4GLLanguage.INSTANCE) {
            return Result.CONTINUE;
        }

        Document document = editor.getDocument();
        CharSequence text = document.getCharsSequence();
        if (c == '"') {
            insertClosingQuote(editor, document, text);
            return Result.CONTINUE;
        }
        if (isWordCharacter(c)) {
            return Result.CONTINUE;
        }

        int separatorOffset = editor.getCaretModel().getOffset() - 1;
        int wordEnd = separatorOffset;
        if (wordEnd <= 0 || separatorOffset >= text.length()) {
            return Result.CONTINUE;
        }

        int wordStart = wordEnd;
        while (wordStart > 0 && isWordCharacter(text.charAt(wordStart - 1))) {
            wordStart--;
        }
        if (wordStart == wordEnd) {
            return Result.CONTINUE;
        }

        String word = text.subSequence(wordStart, wordEnd).toString();
        String canonicalWord = Sage4GLLexer.keywordWithCanonicalCase(word);
        if (canonicalWord == null || canonicalWord.equals(word) || !isCodeToken(text, document, wordStart, wordEnd)) {
            return Result.CONTINUE;
        }

        document.replaceString(wordStart, wordEnd, canonicalWord);
        return Result.CONTINUE;
    }

    private static void insertClosingQuote(Editor editor, Document document, CharSequence text) {
        int quoteOffset = editor.getCaretModel().getOffset() - 1;
        if (quoteOffset < 0 || text.charAt(quoteOffset) != '"') {
            return;
        }
        boolean insideStringOrComment = isInsideStringOrComment(text, document, quoteOffset);
        if (insideStringOrComment) {
            if (quoteOffset + 1 < text.length() && text.charAt(quoteOffset + 1) == '"') {
                document.deleteString(quoteOffset, quoteOffset + 1);
                editor.getCaretModel().moveToOffset(quoteOffset + 1);
            }
            return;
        }
        document.insertString(quoteOffset + 1, "\"");
    }

    private static boolean isInsideStringOrComment(CharSequence text, Document document, int offset) {
        int lineStart = document.getLineStartOffset(document.getLineNumber(offset));
        Sage4GLLexer lexer = new Sage4GLLexer();
        lexer.start(text, lineStart, offset, 0);
        while (lexer.getTokenType() != null) {
            IElementType tokenType = lexer.getTokenType();
            if (lexer.getTokenEnd() == offset && (tokenType == DOUBLE_QUOTED_STRING
                    || tokenType == SINGLE_QUOTED_STRING || tokenType == LINE_COMMENT)) {
                return true;
            }
            lexer.advance();
        }
        return false;
    }

    private static boolean isCodeToken(CharSequence text, Document document, int wordStart, int wordEnd) {
        int lineStart = document.getLineStartOffset(document.getLineNumber(wordStart));
        Sage4GLLexer lexer = new Sage4GLLexer();
        lexer.start(text, lineStart, wordEnd, 0);
        while (lexer.getTokenType() != null && lexer.getTokenStart() <= wordStart) {
            IElementType tokenType = lexer.getTokenType();
            if (lexer.getTokenStart() == wordStart && lexer.getTokenEnd() == wordEnd) {
                return tokenType == IDENTIFIER || tokenType == KEYWORD_1 || tokenType == KEYWORD_2
                        || tokenType == KEYWORD_3 || tokenType == KEYWORD_4;
            }
            lexer.advance();
        }
        return false;
    }

    private static boolean isWordCharacter(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '$';
    }
}