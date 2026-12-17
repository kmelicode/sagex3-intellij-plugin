package com.kmelicode.fourgl.formatting;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class Sage4GLIndentationTest {
    @Test
    public void indentsNestedSubprogramAndConditionalBlocks() {
        List<String> lines = List.of(
                "Subprog TEST()",
                "If CONDITION",
                "For I = 1 To 3",
                "Next I",
                "Else",
                "Endif",
                "End"
        );

        assertEquals(List.of(0, 1, 2, 2, 1, 1, 0), Sage4GLIndentation.calculateIndentLevels(lines));
    }

    @Test
    public void handlesCaseBranchesAndInlineClosures() {
        List<String> lines = List.of(
                "Case ACTION",
                "When \"OPEN\"",
                "If CONDITION : Call RUN() : Endif",
                "When Default",
                "Endcase",
                "If CONDITION : Endif",
                "Local Integer VALUE"
        );

        assertEquals(List.of(0, 1, 2, 1, 0, 0, 0), Sage4GLIndentation.calculateIndentLevels(lines));
    }

    @Test
    public void ignoresKeywordsInsideCommentsAndStrings() {
        List<String> lines = List.of(
                "# If CONDITION",
                "Local Char MESSAGE : MESSAGE = \"Endif\" # Case ACTION",
                "$$ACTION",
                "Return"
        );

        assertEquals(List.of(0, 0, 0, 0), Sage4GLIndentation.calculateIndentLevels(lines));
    }
}
