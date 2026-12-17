package com.kmelicode.fourgl.reference;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiReference;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

public class Sage4GLSubprogReferenceTest extends BasePlatformTestCase {
    public void testResolvesCallToSubprogInSameFile() {
        PsiFile file = myFixture.configureByText("same.src", "Call LOCAL\nSubprog LOCAL\nEnd\n");
        int targetOffset = file.getText().indexOf("LOCAL");

        PsiReference reference = referenceAt(file, targetOffset);

        assertNotNull(reference);
        PsiElement declaration = reference.resolve();
        assertNotNull(declaration);
        assertEquals("LOCAL", declaration.getText());
        assertTrue(declaration.getTextOffset() > targetOffset);
    }

    public void testResolvesCallToFunprogInAnotherFile() {
        myFixture.addFileToProject("library.src", "Funprog REMOTE\nEnd\n");
        PsiFile caller = myFixture.configureByText("caller.src", "Call REMOTE\n");
        int targetOffset = caller.getText().indexOf("REMOTE");

        PsiReference reference = referenceAt(caller, targetOffset);

        assertNotNull(reference);
        PsiElement declaration = reference.resolve();
        assertNotNull(declaration);
        assertEquals("REMOTE", declaration.getText());
    }

    private static PsiReference referenceAt(PsiFile file, int offset) {
        PsiElement target = file.findElementAt(offset);
        return target == null ? null : target.getReference();
    }
}