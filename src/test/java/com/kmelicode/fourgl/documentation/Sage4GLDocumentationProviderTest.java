package com.kmelicode.fourgl.documentation;

import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElement;
import org.junit.Test;

import java.lang.reflect.Proxy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static com.kmelicode.fourgl.language.Sage4GLTokenTypes.KEYWORD_2;

public class Sage4GLDocumentationProviderTest {
    @Test
    public void loadsDefinitionsFromTheBundledManualIndex() {
        Sage4GLDocs.Entry entry = Sage4GLDocs.find("Readlock");

        assertNotNull(entry);
        assertEquals("Readlock permet de faire des lectures sur une table, par une clé d'accès ou un index temporaire, en verrouillant l'enregistrement lu.",
                entry.brief);
    }

    @Test
    public void rendersLoadedDefinitionAsDocumentationHtml() {
        Sage4GLDocs.Entry entry = Sage4GLDocs.find("Readlock");
        assertNotNull(entry);

        String html = Sage4GLDocRenderer.render(entry);

        assertTrue(html.contains("<b>Readlock</b>"));
        assertTrue(html.contains("mode_lect"));
    }

    @Test
    public void loadsDefinitionForIfKeyword() {
        Sage4GLDocs.Entry entry = Sage4GLDocs.find("If");

        assertNotNull(entry);
        assertEquals("If", entry.name());
    }

    @Test
    public void providesDocumentationForSubprogAndFunprog() {
        Sage4GLDocs.Entry subprog = Sage4GLDocs.find("Subprog");
        Sage4GLDocs.Entry funprog = Sage4GLDocs.find("Funprog");

        assertNotNull(subprog);
        assertNotNull(funprog);
        assertEquals("Subprog", subprog.name());
        assertTrue(subprog.brief.contains("sous-programme"));
        assertTrue(Sage4GLDocRenderer.render(subprog).contains("<b>Subprog</b>"));
    }

    @Test
    public void documentationProviderRendersSubprogQuickDocumentation() {
        ASTNode node = (ASTNode) Proxy.newProxyInstance(ASTNode.class.getClassLoader(),
                new Class<?>[]{ASTNode.class}, (proxy, method, args) ->
                        method.getName().equals("getElementType") ? KEYWORD_2 : null);
        PsiElement element = (PsiElement) Proxy.newProxyInstance(PsiElement.class.getClassLoader(),
                new Class<?>[]{PsiElement.class}, (proxy, method, args) -> {
                    if (method.getName().equals("getNode")) {
                        return node;
                    }
                    if (method.getName().equals("getText")) {
                        return "Subprog";
                    }
                    return null;
                });
        Sage4GLDocumentationProvider provider = new Sage4GLDocumentationProvider();

        assertNotNull(provider.getQuickNavigateInfo(element, null));
        assertTrue(provider.generateDoc(element, null).contains("<b>Subprog</b>"));
    }

    @Test
    public void returnsNoDefinitionForKeywordsMissingFromTheManualIndex() {
        assertNull(Sage4GLDocs.find("Endcase"));
    }
}
