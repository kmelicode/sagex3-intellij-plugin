package com.kmelicode.fourgl.editor;

import com.intellij.openapi.actionSystem.IdeActions;
import com.intellij.testFramework.EditorTestUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

public class Sage4GLEditorEditingTest extends BasePlatformTestCase {
    public void testEnterAfterForCreatesIndentedBodyAndNext() {
        myFixture.configureByText("for-block.src", "For I = 1 To 10<caret>");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("For I = 1 To 10\n    \nNext", myFixture.getEditor().getDocument().getText());
        assertEquals("For I = 1 To 10\n    ".length(), myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testEnterAfterIfCreatesIndentedBodyAndEndif() {
        myFixture.configureByText("if-block.src", "If VALUE = 1<caret>");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("If VALUE = 1\n    \nEndif", myFixture.getEditor().getDocument().getText());
        assertEquals("If VALUE = 1\n    ".length(), myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testEnterAfterWhileCreatesIndentedBodyAndWend() {
        myFixture.configureByText("while-block.src", "While VALUE < 10<caret>");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("While VALUE < 10\n    \nWend", myFixture.getEditor().getDocument().getText());
        assertEquals("While VALUE < 10\n    ".length(), myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testEnterAfterRepeatCreatesIndentedBodyAndUntil() {
        myFixture.configureByText("repeat-block.src", "Repeat<caret>");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("Repeat\n    \nUntil", myFixture.getEditor().getDocument().getText());
        assertEquals("Repeat\n    ".length(), myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testEnterBeforeExistingWhileCloserDoesNotDuplicateIt() {
        myFixture.configureByText("while-existing-closer.src", "While VALUE < 10<caret>\nWend");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("While VALUE < 10\n    \nWend", myFixture.getEditor().getDocument().getText());
    }

    public void testEnterBeforeExistingRepeatCloserDoesNotDuplicateIt() {
        myFixture.configureByText("repeat-existing-closer.src", "Repeat<caret>\nUntil");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("Repeat\n    \nUntil", myFixture.getEditor().getDocument().getText());
    }

    public void testEnterAfterNestedRepeatKeepsOuterWhileWend() {
        myFixture.configureByText("nested-repeat.src", "While VALUE < 10\n    Repeat<caret>\nWend");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("While VALUE < 10\n    Repeat\n        \n    Until\nWend",
                myFixture.getEditor().getDocument().getText());
        assertEquals("While VALUE < 10\n    Repeat\n        ".length(),
                myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testEnterBeforeExistingBlockCloserDoesNotDuplicateIt() {
        myFixture.configureByText("for-existing-closer.src", "For I = 1 To 10<caret>\nNext");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("For I = 1 To 10\n    \nNext", myFixture.getEditor().getDocument().getText());
    }

    public void testEnterAfterNestedForKeepsOuterNextAndInsertsInnerNext() {
        myFixture.configureByText("nested-for.src", "For I = 1 To 10\n    For J = 1 To 10<caret>\nNext");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("For I = 1 To 10\n    For J = 1 To 10\n        \n    Next\nNext",
                myFixture.getEditor().getDocument().getText());
        assertEquals("For I = 1 To 10\n    For J = 1 To 10\n        ".length(),
                myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testEnterAfterIfInCommentDoesNotInsertEndif() {
        myFixture.configureByText("if-comment.src", "# If VALUE = 1<caret>");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("# If VALUE = 1\n", myFixture.getEditor().getDocument().getText());
    }

    public void testEnterAfterForInPlainTextDoesNotInsertNext() {
        myFixture.configureByText("for-block.txt", "For I = 1 To 10<caret>");

        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER);

        assertEquals("For I = 1 To 10\n", myFixture.getEditor().getDocument().getText());
    }

    public void testTypingLowercaseKeywordsCapitalizesThem() {
        myFixture.configureByText("keyword-case.src", "<caret>");

        myFixture.type("if where ifx ");

        assertEquals("If Where ifx ", myFixture.getEditor().getDocument().getText());
    }

    public void testTypingKeywordLikeTextInCommentAndStringDoesNotCapitalizeIt() {
        myFixture.configureByText("keyword-case-context.src", "<caret>");

        myFixture.type("# if\n\"where\" ");

        assertEquals("# if\n\"where\" ", myFixture.getEditor().getDocument().getText());
    }

    public void testTypingOpeningParenthesisInsertsClosingParenthesis() {
        myFixture.configureByText("parenthesis.src", "<caret>");

        myFixture.type('(');

        assertEquals("()", myFixture.getEditor().getDocument().getText());
        assertEquals(1, myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testTypingOpeningBracketInsertsClosingBracket() {
        myFixture.configureByText("bracket.src", "<caret>");

        myFixture.type('[');

        assertEquals("[]", myFixture.getEditor().getDocument().getText());
        assertEquals(1, myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testTypingDoubleQuoteInsertsClosingQuote() {
        myFixture.configureByText("double-quote.src", "<caret>");

        myFixture.type('"');

        assertEquals("\"\"", myFixture.getEditor().getDocument().getText());
        assertEquals(1, myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testTypingDoubleQuoteInCommentDoesNotInsertClosingQuote() {
        myFixture.configureByText("double-quote-comment.src", "# <caret>");

        myFixture.type('"');

        assertEquals("# \"", myFixture.getEditor().getDocument().getText());
    }

    public void testTypingClosingDoubleQuoteInsideStringDoesNotInsertAnotherQuote() {
        myFixture.configureByText("double-quote-string.src", "\"text<caret>");

        myFixture.type('"');

        assertEquals("\"text\"", myFixture.getEditor().getDocument().getText());
    }

    public void testTypingClosingDoubleQuoteSkipsAutoInsertedQuote() {
        myFixture.configureByText("double-quote-skip.src", "<caret>");

        myFixture.type('"');
        myFixture.type('"');

        assertEquals("\"\"", myFixture.getEditor().getDocument().getText());
        assertEquals(2, myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testTypingClosingParenthesisSkipsExistingPair() {
        myFixture.configureByText("parenthesis-skip.src", "<caret>");

        myFixture.type('(');
        myFixture.type(')');

        assertEquals("()", myFixture.getEditor().getDocument().getText());
        assertEquals(2, myFixture.getEditor().getCaretModel().getOffset());
    }

    public void testBackspaceAtBeginningOfLineRemovesLineBreakInPlainText() {
        myFixture.configureByText("plain.txt", "Call FIRST\n<caret>Call SECOND\n");
        assertEquals("Call FIRST\n".length(), myFixture.getEditor().getCaretModel().getOffset());

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("Call FIRSTCall SECOND\n", myFixture.getEditor().getDocument().getText());
    }

    public void testCommentLineUsesHashPrefix() {
        myFixture.configureByText("comment.src", "<caret>Call FIRST\n");

        myFixture.performEditorAction(IdeActions.ACTION_COMMENT_LINE);

        assertEquals("#Call FIRST\n", myFixture.getEditor().getDocument().getText());
    }

    public void testCommentLineActionUncommentsHashPrefix() {
        myFixture.configureByText("uncomment.src", "<caret>#Call FIRST\n");

        myFixture.performEditorAction(IdeActions.ACTION_COMMENT_LINE);

        assertEquals("Call FIRST\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceAtBeginningOfLineRemovesLineBreak() {
        myFixture.configureByText("backspace.src", "Call FIRST\n<caret>Call SECOND\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("Call FIRSTCall SECOND\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceAfterDateCommentRemovesLineBreak() {
        myFixture.configureByText("date-comment.src", "#Raz a date\n<caret>Y_DATE = [0/0/0]\nRaz [L]Y_DATE\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("#Raz a dateY_DATE = [0/0/0]\nRaz [L]Y_DATE\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceOnDateCommentInPlainText() {
        myFixture.configureByText("date-comment.txt", "#Raz a date\n<caret>Y_DATE = [0/0/0]\nRaz [L]Y_DATE\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("#Raz a dateY_DATE = [0/0/0]\nRaz [L]Y_DATE\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceBeforeRazWithoutCommentRemovesLineBreak() {
        myFixture.configureByText("date-command-no-comment.src", "Y_DATE = [0/0/0]\n<caret>Raz [L]Y_DATE\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("Y_DATE = [0/0/0]Raz [L]Y_DATE\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceBeforeRazRemovesLineBreak() {
        myFixture.configureByText("date-command.src", "#Raz a date\nY_DATE = [0/0/0]\n<caret>Raz [L]Y_DATE\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("#Raz a date\nY_DATE = [0/0/0]Raz [L]Y_DATE\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceAfterBlankLineRemovesBlankLine() {
        myFixture.configureByText("backspace-blank.src", "Fonctions\n\n<caret>cx\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("Fonctions\ncx\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceAfterCrLfBlankLineRemovesBlankLine() {
        myFixture.configureByText("backspace-crlf-blank.src", "Fonctions\r\n\r\n<caret>cx\r\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("Fonctions\ncx\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceAfterIndentedBlankLineRemovesBlankLineAndItsIndent() {
        myFixture.configureByText("backspace-indented-blank.src", "Fonctions\n    \n<caret>cx\n");
        assertEquals("4GL", myFixture.getFile().getLanguage().getID());

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("Fonctions\ncx\n", myFixture.getEditor().getDocument().getText());
    }

    public void testBackspaceOnBlankLineRemovesBlankLine() {
        myFixture.configureByText("backspace-on-blank.src", "Fonctions\n<caret>\ncx\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_BACKSPACE, true);

        assertEquals("Fonctions\ncx\n", myFixture.getEditor().getDocument().getText());
    }

    public void testDeleteAtEndOfLineRemovesLineBreak() {
        myFixture.configureByText("delete.src", "Call FIRST<caret>\nCall SECOND\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_DELETE, true);

        assertEquals("Call FIRSTCall SECOND\n", myFixture.getEditor().getDocument().getText());
    }

    public void testDeleteOnBlankLineRemovesBlankLine() {
        myFixture.configureByText("delete-blank.src", "Fonctions\n<caret>\ncx\n");

        EditorTestUtil.executeAction(myFixture.getEditor(), IdeActions.ACTION_EDITOR_DELETE, true);

        assertEquals("Fonctions\ncx\n", myFixture.getEditor().getDocument().getText());
    }
}
