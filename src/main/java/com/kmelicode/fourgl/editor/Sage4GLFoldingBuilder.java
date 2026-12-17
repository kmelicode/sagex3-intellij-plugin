package com.kmelicode.fourgl.editor;

import com.intellij.lang.ASTNode;
import com.intellij.lang.folding.FoldingBuilder;
import com.intellij.lang.folding.FoldingDescriptor;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.LINE;
import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.LINE_COMMENT;

public final class Sage4GLFoldingBuilder implements FoldingBuilder {
    @Override
    public FoldingDescriptor @NotNull [] buildFoldRegions(@NotNull ASTNode node, @NotNull Document document) {
        List<FoldingDescriptor> descriptors = new ArrayList<>();
        ArrayDeque<BlockStart> blocks = new ArrayDeque<>();

        for (ASTNode line = node.getFirstChildNode(); line != null; line = line.getTreeNext()) {
            if (line.getElementType() != LINE) {
                continue;
            }
            String keyword = firstWord(line);
            if (keyword == null) {
                continue;
            }

            BlockType closingBlock = BlockType.closedBy(keyword);
            if (closingBlock != null) {
                closeBlock(closingBlock, line, document, blocks, descriptors);
            } else {
                BlockType openingBlock = BlockType.openedBy(keyword);
                if (openingBlock != null) {
                    blocks.push(new BlockStart(openingBlock, line));
                }
            }
        }

        descriptors.sort((first, second) -> Integer.compare(
                first.getRange().getStartOffset(), second.getRange().getStartOffset()));
        return descriptors.toArray(FoldingDescriptor.EMPTY_ARRAY);
    }

    @Override
    public @Nullable String getPlaceholderText(@NotNull ASTNode node) {
        return node.getText().stripTrailing() + " …";
    }

    @Override
    public boolean isCollapsedByDefault(@NotNull ASTNode node) {
        return false;
    }

    private static void closeBlock(BlockType closingBlock, ASTNode closingLine, Document document,
                                   ArrayDeque<BlockStart> blocks, List<FoldingDescriptor> descriptors) {
        int blocksToClose = 0;
        for (BlockStart block : blocks) {
            blocksToClose++;
            if (block.type == closingBlock) {
                for (int i = 0; i < blocksToClose; i++) {
                    blocks.pop();
                }
                addDescriptor(block, closingLine, document, descriptors);
                return;
            }
        }
    }

    private static void addDescriptor(BlockStart block, ASTNode closingLine, Document document,
                                      List<FoldingDescriptor> descriptors) {
        int endLine = document.getLineNumber(closingLine.getStartOffset());
        int startOffset = block.line.getStartOffset();
        int endOffset = document.getLineEndOffset(endLine);
        if (endOffset > startOffset) {
            descriptors.add(new FoldingDescriptor(block.line, new TextRange(startOffset, endOffset)));
        }
    }

    private static @Nullable String firstWord(ASTNode line) {
        for (ASTNode token = line.getFirstChildNode(); token != null; token = token.getTreeNext()) {
            IElementType type = token.getElementType();
            if (type == TokenType.WHITE_SPACE) {
                continue;
            }
            if (type == LINE_COMMENT) {
                return null;
            }
            String text = token.getText();
            if (!text.isEmpty() && (Character.isLetter(text.charAt(0)) || text.charAt(0) == '_')) {
                return text.toUpperCase(Locale.ROOT);
            }
            return null;
        }
        return null;
    }

    private record BlockStart(BlockType type, ASTNode line) {
    }

    private enum BlockType {
        SUBPROGRAM("END", "SUBPROG", "FUNPROG", "FUNCTION"),
        IF("ENDIF", "IF"),
        FOR("NEXT", "FOR"),
        WHILE("WEND", "WHILE"),
        REPEAT("UNTIL", "REPEAT"),
        CASE("ENDCASE", "CASE");

        private final String closingKeyword;
        private final List<String> openingKeywords;

        BlockType(String closingKeyword, String... openingKeywords) {
            this.closingKeyword = closingKeyword;
            this.openingKeywords = List.of(openingKeywords);
        }

        private static @Nullable BlockType openedBy(String keyword) {
            for (BlockType type : values()) {
                if (type.openingKeywords.contains(keyword)) {
                    return type;
                }
            }
            return null;
        }

        private static @Nullable BlockType closedBy(String keyword) {
            for (BlockType type : values()) {
                if (type.closingKeyword.equals(keyword)) {
                    return type;
                }
            }
            return null;
        }
    }
}
