package com.kmelicode.fourgl.editor;

import com.intellij.lang.folding.FoldingDescriptor;
import com.intellij.openapi.editor.Document;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiFile;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.util.ArrayList;
import java.util.List;

public class Sage4GLFoldingBuilderTest extends BasePlatformTestCase {
    public void testBuildsFoldsForSubprogramsAndNestedControlBlocks() {
        String source = "subprog Main\n"
                + "If ready Then\n"
                + "For i = 1 To 2\n"
                + "Call work\n"
                + "Next\n"
                + "Else\n"
                + "While active\n"
                + "Call work\n"
                + "Wend\n"
                + "Endif\n"
                + "Case value\n"
                + "When 1\n"
                + "Call work\n"
                + "Endcase\n"
                + "End\n"
                + "Funprog Calculate\n"
                + "Return 1\n"
                + "End\n";
        PsiFile file = myFixture.configureByText("fold.src", source);

        FoldingDescriptor[] descriptors = buildFoldRegions(file);

        assertEquals(6, descriptors.length);
        List<String> placeholders = new ArrayList<>();
        for (FoldingDescriptor descriptor : descriptors) {
            placeholders.add(descriptor.getPlaceholderText());
        }
        assertTrue(placeholders.contains("subprog Main …"));
        assertTrue(placeholders.contains("If ready Then …"));
        assertTrue(placeholders.contains("For i = 1 To 2 …"));
        assertTrue(placeholders.contains("While active …"));
        assertTrue(placeholders.contains("Case value …"));
        assertTrue(placeholders.contains("Funprog Calculate …"));
    }

    public void testIgnoresKeywordsInCommentsAndStringsAndUnclosedBlocks() {
        PsiFile file = myFixture.configureByText("incomplete.src",
                "# If ignored\n"
                        + "Subprog Main\n"
                        + "Call \"If\"\n"
                        + "If ready Then\n"
                        + "Call \"End\"\n"
                        + "Endif\n"
                        + "End\n"
                        + "For i = 1 To 2\n");

        FoldingDescriptor[] descriptors = buildFoldRegions(file);

        assertEquals(2, descriptors.length);
        assertTrue(descriptors[0].getPlaceholderText().startsWith("Subprog Main"));
        assertTrue(descriptors[1].getPlaceholderText().startsWith("If ready Then"));
    }

    public void testFoldRangePreservesLeadingIndentation() {
        PsiFile file = myFixture.configureByText("indented.src",
                "  Subprog Main\n"
                        + "    Call WORK\n"
                        + "  End\n");

        FoldingDescriptor[] descriptors = buildFoldRegions(file);

        assertEquals(1, descriptors.length);
        assertEquals(2, descriptors[0].getRange().getStartOffset());
        assertEquals("Subprog Main …", descriptors[0].getPlaceholderText());
    }

    private FoldingDescriptor[] buildFoldRegions(PsiFile file) {
        Document document = PsiDocumentManager.getInstance(getProject()).getDocument(file);
        assertNotNull(document);
        return new Sage4GLFoldingBuilder().buildFoldRegions(file.getNode(), document);
    }
}
