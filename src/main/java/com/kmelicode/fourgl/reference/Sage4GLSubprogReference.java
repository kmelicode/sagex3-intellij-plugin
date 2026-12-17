package com.kmelicode.fourgl.reference;

import com.intellij.lang.ASTNode;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.PsiReferenceBase;
import com.intellij.psi.search.FileTypeIndex;
import com.intellij.psi.search.GlobalSearchScope;
import com.kmelicode.fourgl.language.Sage4GLFileType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Collection;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.IDENTIFIER;

final class Sage4GLSubprogReference extends PsiReferenceBase<PsiElement> {
    Sage4GLSubprogReference(@NotNull PsiElement element) {
        super(element, TextRange.from(0, element.getTextLength()), true);
    }

    static boolean isCallTarget(@NotNull PsiElement element) {
        PsiElement previous = previousSignificantSibling(element);
        return previous != null && "Call".equalsIgnoreCase(previous.getText());
    }

    @Override
    public @Nullable PsiElement resolve() {
        PsiFile sourceFile = myElement.getContainingFile();
        String targetName = myElement.getText();
        PsiElement declaration = findDeclaration(sourceFile, targetName);
        if (declaration != null) {
            return declaration;
        }

        Project project = myElement.getProject();
        PsiManager psiManager = PsiManager.getInstance(project);
        Collection<VirtualFile> files = FileTypeIndex.getFiles(
                Sage4GLFileType.INSTANCE, GlobalSearchScope.projectScope(project));
        for (VirtualFile file : files) {
            if (file.equals(sourceFile.getVirtualFile())) {
                continue;
            }
            PsiFile candidate = psiManager.findFile(file);
            if (candidate == null) {
                continue;
            }
            declaration = findDeclaration(candidate, targetName);
            if (declaration != null) {
                return declaration;
            }
        }
        return null;
    }

    private static @Nullable PsiElement findDeclaration(@NotNull PsiFile file, @NotNull String name) {
        ArrayDeque<ASTNode> pending = new ArrayDeque<>();
        pending.add(file.getNode());
        while (!pending.isEmpty()) {
            ASTNode node = pending.removeFirst();
            if (node.getElementType() == IDENTIFIER && isDeclarationName(node)
                    && name.equalsIgnoreCase(node.getText())) {
                return node.getPsi();
            }
            for (ASTNode child = node.getFirstChildNode(); child != null; child = child.getTreeNext()) {
                pending.addLast(child);
            }
        }
        return null;
    }

    private static boolean isDeclarationName(@NotNull ASTNode node) {
        for (ASTNode previous = node.getTreePrev(); previous != null && previous.getTreeParent() == node.getTreeParent();
             previous = previous.getTreePrev()) {
            if (!previous.getText().trim().isEmpty()) {
                String keyword = previous.getText();
                return "Subprog".equalsIgnoreCase(keyword) || "Funprog".equalsIgnoreCase(keyword);
            }
        }
        return false;
    }

    private static @Nullable PsiElement previousSignificantSibling(@NotNull PsiElement element) {
        PsiElement parent = element.getParent();
        for (PsiElement previous = element.getPrevSibling(); previous != null && previous.getParent() == parent;
             previous = previous.getPrevSibling()) {
            if (!previous.getText().trim().isEmpty()) {
                return previous;
            }
        }
        return null;
    }
}