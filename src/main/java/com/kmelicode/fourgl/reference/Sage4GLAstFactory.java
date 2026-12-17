package com.kmelicode.fourgl.reference;

import com.intellij.lang.DefaultASTFactoryImpl;
import com.intellij.psi.impl.source.tree.LeafElement;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.IDENTIFIER;

public final class Sage4GLAstFactory extends DefaultASTFactoryImpl {
    @Override
    public @NotNull LeafElement createLeaf(@NotNull IElementType type, @NotNull CharSequence text) {
        if (type == IDENTIFIER) {
            return new Sage4GLIdentifierElement(type, text);
        }
        return super.createLeaf(type, text);
    }
}