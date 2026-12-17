package com.kmelicode.fourgl.editor;

import com.intellij.application.options.CodeStyle;
import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegate;
import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegateAdapter;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiFile;
import com.kmelicode.fourgl.language.Sage4GLLanguage;
import org.jetbrains.annotations.NotNull;

import static com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegate.Result.Continue;

public final class Sage4GLBlockCompletionHandler extends EnterHandlerDelegateAdapter {
    @Override
    public @NotNull EnterHandlerDelegate.Result postProcessEnter(@NotNull PsiFile file,
                                                                  @NotNull Editor editor,
                                                                  @NotNull DataContext dataContext) {
        if (file.getLanguage() != Sage4GLLanguage.INSTANCE) {
            return Continue;
        }

        Document document = editor.getDocument();
        int caretOffset = editor.getCaretModel().getOffset();
        int currentLine = document.getLineNumber(caretOffset);
        if (currentLine == 0) {
            return Continue;
        }

        int bodyStart = document.getLineStartOffset(currentLine);
        int bodyEnd = document.getLineEndOffset(currentLine);
        CharSequence text = document.getCharsSequence();
        if (!isWhitespace(text, bodyStart, bodyEnd)) {
            return Continue;
        }

        int headerLine = currentLine - 1;
        int headerStart = document.getLineStartOffset(headerLine);
        int headerEnd = document.getLineEndOffset(headerLine);
        String header = text.subSequence(headerStart, headerEnd).toString();
        String opener = firstWord(header);
        String closer = closingKeyword(opener);
        if (closer == null) {
            return Continue;
        }

        String headerIndent = leadingWhitespace(header);
        String bodyIndent = headerIndent + indentUnit(file, document);
        document.replaceString(bodyStart, bodyEnd, bodyIndent);
        int bodyCaret = bodyStart + bodyIndent.length();

        if (!hasImmediateCloser(document, currentLine + 1, closer, headerIndent)) {
            document.insertString(bodyCaret, "\n" + headerIndent + closer);
        }
        editor.getCaretModel().moveToOffset(bodyCaret);
        return Continue;
    }

    private static boolean isWhitespace(CharSequence text, int start, int end) {
        for (int i = start; i < end; i++) {
            if (!Character.isWhitespace(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static String firstWord(String line) {
        int start = 0;
        while (start < line.length() && Character.isWhitespace(line.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < line.length() && isWordCharacter(line.charAt(end))) {
            end++;
        }
        return line.substring(start, end);
    }

    private static String leadingWhitespace(String line) {
        int end = 0;
        while (end < line.length() && Character.isWhitespace(line.charAt(end))) {
            end++;
        }
        return line.substring(0, end);
    }

    private static String closingKeyword(String opener) {
        if ("For".equalsIgnoreCase(opener)) {
            return "Next";
        }
        if ("If".equalsIgnoreCase(opener)) {
            return "Endif";
        }
        if ("While".equalsIgnoreCase(opener)) {
            return "Wend";
        }
        if ("Repeat".equalsIgnoreCase(opener)) {
            return "Until";
        }
        if ("Case".equalsIgnoreCase(opener)) {
            return "Endcase";
        }
        return null;
    }

    private static boolean hasImmediateCloser(Document document, int lineNumber, String closer, String expectedIndent) {
        if (lineNumber >= document.getLineCount()) {
            return false;
        }
        int start = document.getLineStartOffset(lineNumber);
        int end = document.getLineEndOffset(lineNumber);
        String line = document.getCharsSequence().subSequence(start, end).toString();
        return closer.equalsIgnoreCase(firstWord(line)) && expectedIndent.equals(leadingWhitespace(line));
    }

    private static String indentUnit(PsiFile file, Document document) {
        var options = CodeStyle.getIndentOptions(file.getProject(), document);
        return options.USE_TAB_CHARACTER ? "\t" : " ".repeat(Math.max(1, options.INDENT_SIZE));
    }

    private static boolean isWordCharacter(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '$';
    }
}