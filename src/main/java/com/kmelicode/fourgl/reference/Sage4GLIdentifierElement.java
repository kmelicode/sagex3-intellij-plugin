package com.kmelicode.fourgl.reference;

import com.intellij.psi.PsiReference;
import com.intellij.psi.impl.source.tree.LeafPsiElement;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class Sage4GLIdentifierElement extends LeafPsiElement {
    Sage4GLIdentifierElement(@NotNull IElementType type, @NotNull CharSequence text) {
        super(type, text);
    }

    @Override
    public PsiReference @NotNull [] getReferences() {
        if (Sage4GLSubprogReference.isCallTarget(this)) {
            return new PsiReference[]{new Sage4GLSubprogReference(this)};
        }
        return PsiReference.EMPTY_ARRAY;
    }

    @Override
    public @Nullable PsiReference getReference() {
        PsiReference[] references = getReferences();
        return references.length == 0 ? null : references[0];
    }
}