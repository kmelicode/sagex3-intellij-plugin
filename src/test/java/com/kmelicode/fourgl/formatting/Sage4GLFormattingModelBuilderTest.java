package com.kmelicode.fourgl.formatting;

import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.ActionPlaces;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.ActionUiKind;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.impl.SimpleDataContext;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

public class Sage4GLFormattingModelBuilderTest extends BasePlatformTestCase {
    public void testActionUpdateRunsOnBackgroundThread() {
        AnAction action = ActionManager.getInstance().getAction(Sage4GLReformatAction.ACTION_ID);

        assertNotNull(action);
        assertEquals(ActionUpdateThread.BGT, action.getActionUpdateThread());
    }

    public void testReformatsIndentationInFilesWithComments() {
        myFixture.configureByText("format.src", "Subprog TEST()\n# note\nIf CONDITION\nCall RUN\nEndif\nEnd\n");

        AnAction action = ActionManager.getInstance().getAction(Sage4GLReformatAction.ACTION_ID);
        assertNotNull(action);
        AnActionEvent event = AnActionEvent.createEvent(action, SimpleDataContext.builder()
                .add(CommonDataKeys.EDITOR, myFixture.getEditor())
                .add(CommonDataKeys.PSI_FILE, myFixture.getFile())
                .build(), null, ActionPlaces.UNKNOWN, ActionUiKind.NONE, null);
        assertSame(myFixture.getEditor(), event.getData(CommonDataKeys.EDITOR));
        assertSame(myFixture.getFile(), event.getData(CommonDataKeys.PSI_FILE));
        action.actionPerformed(event);

        assertEquals("Subprog TEST()\n    # note\n    If CONDITION\n        Call RUN\n    Endif\nEnd\n",
                myFixture.getEditor().getDocument().getText());
    }
}
