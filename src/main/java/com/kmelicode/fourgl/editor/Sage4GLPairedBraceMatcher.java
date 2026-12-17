package com.kmelicode.fourgl.editor;

import com.intellij.lang.BracePair;
import com.intellij.lang.PairedBraceMatcher;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.*;

public final class Sage4GLPairedBraceMatcher implements PairedBraceMatcher {
    private static final BracePair[] PAIRS = {
            new BracePair(LEFT_PARENTHESIS, RIGHT_PARENTHESIS, false),
            new BracePair(LEFT_SQUARE_BRACKET, RIGHT_SQUARE_BRACKET, false)
    };

    @Override
    public BracePair @NotNull [] getPairs() {
        return PAIRS.clone();
    }

    @Override
    public boolean isPairedBracesAllowedBeforeType(@NotNull IElementType lbraceType, @Nullable IElementType contextType) {
        return true;
    }

    @Override
    public int getCodeConstructStart(@NotNull PsiFile file, int openingBraceOffset) {
        return openingBraceOffset;
    }
}
