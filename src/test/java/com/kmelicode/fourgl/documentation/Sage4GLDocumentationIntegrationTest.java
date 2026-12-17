package com.kmelicode.fourgl.documentation;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

public class Sage4GLDocumentationIntegrationTest extends BasePlatformTestCase {
    public void testProvidesQuickDocumentationForLowercaseDocumentedIdentifier() {
        PsiFile file = myFixture.configureByText("docs.src", "subprog Main\n");
        int offset = file.getText().indexOf("subprog");
        PsiElement element = file.findElementAt(offset);
        Sage4GLDocumentationProvider provider = new Sage4GLDocumentationProvider();

        assertNotNull(element);
        assertNotNull(provider.getCustomDocumentationElement(myFixture.getEditor(), file, element, offset));
        assertNotNull(provider.getQuickNavigateInfo(element, null));
        assertTrue(provider.generateDoc(element, null).contains("<b>Subprog</b>"));
    }
}
