package com.kmelicode.fourgl.language;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.lang.ASTNode;
import com.intellij.lang.ParserDefinition;
import com.intellij.lang.PsiBuilder;
import com.intellij.lang.PsiParser;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.project.Project;
import com.intellij.psi.FileViewProvider;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IFileElementType;
import com.intellij.psi.tree.TokenSet;
import org.jetbrains.annotations.NotNull;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.*;

public final class Sage4GLParserDefinition implements ParserDefinition {
    private static final TokenSet WHITESPACE_TOKENS = TokenSet.create(TokenType.WHITE_SPACE);
    private static final TokenSet COMMENT_TOKENS = TokenSet.create(LINE_COMMENT);
    private static final TokenSet STRING_TOKENS = TokenSet.create(DOUBLE_QUOTED_STRING, SINGLE_QUOTED_STRING);

    @Override
    public @NotNull Lexer createLexer(Project project) {
        return new Sage4GLLexer();
    }

    @Override
    public @NotNull PsiParser createParser(Project project) {
        return (root, builder) -> {
            PsiBuilder.Marker file = builder.mark();
            CharSequence text = builder.getOriginalText();
            while (!builder.eof()) {
                builder.getTokenType();
                if (builder.eof()) {
                    break;
                }
                PsiBuilder.Marker line = builder.mark();
                while (!builder.eof()) {
                    int previousOffset = builder.getCurrentOffset();
                    builder.advanceLexer();
                    int nextOffset = builder.getCurrentOffset();
                    if (containsLineBreak(text, previousOffset, nextOffset)) {
                        break;
                    }
                }
                line.done(LINE);
            }
            file.done(FILE);
            return builder.getTreeBuilt();
        };
    }

    @Override
    public @NotNull IFileElementType getFileNodeType() {
        return FILE;
    }

    private static boolean containsLineBreak(@NotNull CharSequence text, int start, int end) {
        for (int offset = start; offset < end; offset++) {
            char character = text.charAt(offset);
            if (character == '\n' || character == '\r') {
                return true;
            }
        }
        return false;
    }

    @Override
    public @NotNull TokenSet getWhitespaceTokens() {
        return WHITESPACE_TOKENS;
    }

    @Override
    public @NotNull TokenSet getCommentTokens() {
        return COMMENT_TOKENS;
    }

    @Override
    public @NotNull TokenSet getStringLiteralElements() {
        return STRING_TOKENS;
    }

    @Override
    public @NotNull PsiElement createElement(@NotNull ASTNode node) {
        return new ASTWrapperPsiElement(node);
    }

    @Override
    public @NotNull PsiFile createFile(@NotNull FileViewProvider viewProvider) {
        return new PsiFileBase(viewProvider, Sage4GLLanguage.INSTANCE) {
            @Override
            public @NotNull FileType getFileType() {
                return Sage4GLFileType.INSTANCE;
            }
        };
    }
}
