package com.kmelicode.fourgl.editor;

import com.intellij.psi.PsiElement;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.TokenSet;
import com.intellij.spellchecker.tokenizer.SpellcheckingStrategy;
import com.intellij.spellchecker.tokenizer.Tokenizer;
import org.jetbrains.annotations.NotNull;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.KEYWORD_1;
import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.KEYWORD_2;
import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.KEYWORD_3;
import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.KEYWORD_4;

public final class Sage4GLSpellcheckingStrategy extends SpellcheckingStrategy {
    private static final TokenSet KEYWORD_TOKENS = TokenSet.create(KEYWORD_1, KEYWORD_2, KEYWORD_3, KEYWORD_4);

    @Override
    public @NotNull Tokenizer<?> getTokenizer(@NotNull PsiElement element) {
        IElementType elementType = element.getNode().getElementType();
        if (KEYWORD_TOKENS.contains(elementType)) {
            return EMPTY_TOKENIZER;
        }
        return super.getTokenizer(element);
    }
}
