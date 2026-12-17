package com.kmelicode.fourgl.documentation;

import com.intellij.lang.documentation.AbstractDocumentationProvider;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.impl.FakePsiElement;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.TokenSet;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.*;

public final class Sage4GLDocumentationProvider extends AbstractDocumentationProvider {
    private static final Logger LOG = Logger.getInstance(Sage4GLDocumentationProvider.class);
    private static final TokenSet KEYWORD_TOKENS = TokenSet.create(KEYWORD_1, KEYWORD_2, KEYWORD_3, KEYWORD_4);
    private static final int MAX_QUICK_INFO = 220;

    @Override
    public @Nullable PsiElement getCustomDocumentationElement(@NotNull Editor editor,
                                                              @NotNull PsiFile file,
                                                              @Nullable PsiElement contextElement,
                                                              int targetOffset) {
        LOG.info("Documentation request: file=" + file.getName()
                + ", language=" + file.getLanguage().getID()
                + ", offset=" + targetOffset
                + ", context=" + describe(contextElement));
        if (isDocumentedElement(contextElement)) {
            LOG.info("Documentation element selected from context: " + describe(contextElement));
            return contextElement;
        }

        PsiElement elementAtOffset = file.findElementAt(targetOffset);
        if (isDocumentedElement(elementAtOffset)) {
            LOG.info("Documentation element selected at offset: " + describe(elementAtOffset));
            return elementAtOffset;
        }

        if (targetOffset > 0) {
            PsiElement elementBeforeOffset = file.findElementAt(targetOffset - 1);
            if (isDocumentedElement(elementBeforeOffset)) {
                LOG.info("Documentation element selected before offset: " + describe(elementBeforeOffset));
                return elementBeforeOffset;
            }
        }

        LOG.info("No documented element found at documentation request offset " + targetOffset);
        return super.getCustomDocumentationElement(editor, file, contextElement, targetOffset);
    }

    @Override
    public @Nullable String generateDoc(@Nullable PsiElement element, @Nullable PsiElement originalElement) {
        LOG.info("generateDoc requested: element=" + describe(element)
                + ", original=" + describe(originalElement));
        Sage4GLDocs.Entry entry = resolveEntry(element, originalElement);
        if (entry == null) {
            LOG.info("generateDoc returned no documentation");
            return null;
        }
        String html = Sage4GLDocRenderer.render(entry);
        LOG.info("generateDoc rendered entry '" + entry.name() + "' (" + html.length() + " HTML characters)");
        return html;
    }

    @Override
    public @Nullable String getQuickNavigateInfo(@Nullable PsiElement element, @Nullable PsiElement originalElement) {
        LOG.info("getQuickNavigateInfo requested: element=" + describe(element)
                + ", original=" + describe(originalElement));
        Sage4GLDocs.Entry entry = resolveEntry(element, originalElement);
        if (entry == null) {
            LOG.info("getQuickNavigateInfo returned no information");
            return null;
        }

        StringBuilder info = new StringBuilder("4GL");
        String kind = Sage4GLDocRenderer.kindLabel(entry.kind);
        if (!kind.isEmpty()) {
            info.append(" (").append(kind).append(')');
        }
        info.append(" — ").append(entry.name());
        if (entry.brief != null && !entry.brief.isEmpty()) {
            String brief = entry.brief.length() > MAX_QUICK_INFO
                    ? entry.brief.substring(0, MAX_QUICK_INFO - 1) + "…"
                    : entry.brief;
            info.append(" : ").append(brief);
        }
        String result = info.toString();
        LOG.info("getQuickNavigateInfo resolved entry '" + entry.name() + "'");
        return result;
    }

    /**
     * Clic sur un lien {@code psi_element://ID} dans la popup de documentation.
     */
    @Override
    public @Nullable PsiElement getDocumentationElementForLink(PsiManager psiManager, String link, PsiElement context) {
        LOG.info("Documentation link requested: link='" + link + "', context=" + describe(context));
        Sage4GLDocs.Entry entry = Sage4GLDocs.byId(link);
        if (entry == null) {
            entry = Sage4GLDocs.find(link);
        }
        LOG.info(entry == null
                ? "Documentation link did not match an entry: '" + link + "'"
                : "Documentation link resolved to entry '" + entry.name() + "'");
        return entry == null || context == null ? null : new DocElement(context, entry);
    }

    /**
     * Documentation d'un élément de la liste d'autocomplétion (si l'objet du lookup est une String).
     */
    @Override
    public @Nullable PsiElement getDocumentationElementForLookupItem(PsiManager psiManager, Object object, PsiElement element) {
        if (!(object instanceof String) || element == null) {
            LOG.info("Documentation lookup item rejected: itemType="
                    + (object == null ? "null" : object.getClass().getName())
                    + ", element=" + describe(element));
            return null;
        }
        Sage4GLDocs.Entry entry = Sage4GLDocs.find((String) object);
        LOG.info(entry == null
                ? "Documentation lookup item not found: '" + object + "'"
                : "Documentation lookup item resolved: '" + object + "' -> '" + entry.name() + "'");
        return entry == null ? null : new DocElement(element, entry);
    }

    private static @Nullable Sage4GLDocs.Entry resolveEntry(@Nullable PsiElement element, @Nullable PsiElement originalElement) {
        if (element instanceof DocElement) {
            Sage4GLDocs.Entry entry = ((DocElement) element).entry;
            LOG.info("Resolved synthetic documentation element to '" + entry.name() + "'");
            return entry;
        }
        PsiElement keyword = getKeywordElement(element, originalElement);
        if (keyword == null) {
            LOG.info("Could not resolve documentation element; element=" + describe(element)
                    + ", original=" + describe(originalElement));
            return null;
        }
        Sage4GLDocs.Entry entry = Sage4GLDocs.find(keyword.getText());
        LOG.info(entry == null
                ? "Documentation index has no entry for " + describe(keyword)
                : "Documentation element " + describe(keyword) + " resolved to '" + entry.name() + "'");
        return entry;
    }

    private static @Nullable PsiElement getKeywordElement(@Nullable PsiElement element, @Nullable PsiElement originalElement) {
        if (isDocumentedElement(element)) {
            return element;
        }
        return isDocumentedElement(originalElement) ? originalElement : null;
    }

    private static boolean isDocumentedElement(@Nullable PsiElement element) {
        if (element == null) {
            LOG.info("Documentation candidate rejected: element is null");
            return false;
        }
        if (element.getNode() == null) {
            LOG.info("Documentation candidate rejected: no AST node for " + describe(element));
            return false;
        }
        IElementType elementType = element.getNode().getElementType();
        if (!KEYWORD_TOKENS.contains(elementType) && elementType != IDENTIFIER) {
            LOG.info("Documentation candidate rejected: unsupported token " + elementType + " for " + describe(element));
            return false;
        }
        boolean found = Sage4GLDocs.find(element.getText()) != null;
        LOG.info("Documentation candidate " + (found ? "matched" : "not found in index")
                + ": token=" + elementType + ", " + describe(element));
        return found;
    }

    private static String describe(@Nullable PsiElement element) {
        if (element == null) {
            return "<null>";
        }
        String text = element.getText();
        if (text != null && text.length() > 80) {
            text = text.substring(0, 77) + "...";
        }
        IElementType elementType = element.getNode() == null ? null : element.getNode().getElementType();
        return element.getClass().getSimpleName() + "[type=" + elementType + ", text='" + text + "']";
    }

    /**
     * Cible fictive d'un lien de documentation : porte l'entrée vers laquelle on navigue.
     */
    private static final class DocElement extends FakePsiElement {
        private final PsiElement parent;
        final Sage4GLDocs.Entry entry;

        DocElement(@NotNull PsiElement parent, @NotNull Sage4GLDocs.Entry entry) {
            this.parent = parent;
            this.entry = entry;
        }

        @Override
        public PsiElement getParent() {
            return parent;
        }

        @Override
        public String getName() {
            return entry.name();
        }

        @Override
        public String getText() {
            return entry.name();
        }

        @Override
        public boolean isPhysical() {
            return false;
        }

        @Override
        public boolean isValid() {
            return parent.isValid();
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof DocElement && ((DocElement) o).entry.id().equals(entry.id());
        }

        @Override
        public int hashCode() {
            return entry.id().hashCode();
        }
    }
}
