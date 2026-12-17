package com.kmelicode.fourgl.formatting;

import com.intellij.formatting.Block;
import com.intellij.formatting.ChildAttributes;
import com.intellij.formatting.FormattingContext;
import com.intellij.formatting.FormattingModel;
import com.intellij.formatting.FormattingModelBuilder;
import com.intellij.formatting.FormattingModelProvider;
import com.intellij.formatting.Indent;
import com.intellij.formatting.Spacing;
import com.intellij.lang.ASTNode;
import com.intellij.psi.codeStyle.CodeStyleSettings;
import com.intellij.psi.formatter.common.AbstractBlock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.LINE;
import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.LINE_COMMENT;

public final class Sage4GLFormattingModelBuilder implements FormattingModelBuilder {
    @Override
    public @NotNull FormattingModel createModel(@NotNull FormattingContext formattingContext) {
        ASTNode fileNode = formattingContext.getPsiElement().getNode();
        CodeStyleSettings settings = formattingContext.getCodeStyleSettings();
        Block rootBlock = new Sage4GLBlock(fileNode, settings, !containsLineComment(fileNode), 0);
        return FormattingModelProvider.createFormattingModelForPsiFile(
                formattingContext.getContainingFile(), rootBlock, settings);
    }

    private static boolean containsLineComment(ASTNode node) {
        for (ASTNode child = node.getFirstChildNode(); child != null; child = child.getTreeNext()) {
            if (child.getElementType() == LINE_COMMENT || containsLineComment(child)) {
                return true;
            }
        }
        return false;
    }

    private static final class Sage4GLBlock extends AbstractBlock {
        private final CodeStyleSettings settings;
        private final boolean fileBlock;
        private final int indentLevel;

        private Sage4GLBlock(ASTNode node, CodeStyleSettings settings, boolean fileBlock, int indentLevel) {
            super(node, null, null);
            this.settings = settings;
            this.fileBlock = fileBlock;
            this.indentLevel = indentLevel;
        }

        @Override
        protected List<Block> buildChildren() {
            if (!fileBlock) {
                return List.of();
            }

            List<ASTNode> lines = new ArrayList<>();
            List<String> lineTexts = new ArrayList<>();
            for (ASTNode child = myNode.getFirstChildNode(); child != null; child = child.getTreeNext()) {
                if (child.getElementType() == LINE) {
                    lines.add(child);
                    lineTexts.add(child.getText());
                }
            }

            List<Integer> levels = Sage4GLIndentation.calculateIndentLevels(lineTexts);
            List<Block> result = new ArrayList<>(lines.size());
            for (int i = 0; i < lines.size(); i++) {
                result.add(new Sage4GLBlock(lines.get(i), settings, false, levels.get(i)));
            }
            return result;
        }

        @Override
        public @Nullable Indent getIndent() {
            if (fileBlock || indentLevel == 0) {
                return Indent.getNoneIndent();
            }
            return Indent.getSpaceIndent(indentLevel * settings.getIndentOptions(
                    myNode.getPsi().getContainingFile().getFileType()).INDENT_SIZE);
        }

        @Override
        public @Nullable Spacing getSpacing(@Nullable Block child1, @NotNull Block child2) {
            return null;
        }

        @Override
        public @NotNull ChildAttributes getChildAttributes(int newChildIndex) {
            return new ChildAttributes(Indent.getNoneIndent(), null);
        }

        @Override
        public boolean isLeaf() {
            return !fileBlock;
        }
    }
}
