package com.kmelicode.fourgl.documentation;

import com.intellij.lang.documentation.DocumentationMarkup;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/** Transforme une {@link Sage4GLDocs.Entry} en HTML pour la fenêtre Quick Documentation. */
final class Sage4GLDocRenderer {
    static final String LINK_PREFIX = "psi_element://";

    /** Ordre d'affichage des sections après la syntaxe ; les autres suivent dans l'ordre du manuel. */
    private static final List<String> ORDER = List.of("PAM", "DSC", "REM", "EXM", "EVO", "ERA");

    private Sage4GLDocRenderer() {
    }

    static @NotNull String render(@NotNull Sage4GLDocs.Entry entry) {
        StringBuilder sb = new StringBuilder("<html><body>");

        // --- définition : la syntaxe, si c'est un bloc de code unique
        Sage4GLDocs.Section syntax = entry.section("SYN");
        boolean syntaxInDefinition = syntax != null && syntax.html != null && isSinglePre(syntax.html);
        sb.append(DocumentationMarkup.DEFINITION_START);
        if (syntaxInDefinition) {
            sb.append(prepare(innerOfPre(syntax.html)));
        } else {
            sb.append("<b>").append(escape(entry.name())).append("</b>");
        }
        sb.append(DocumentationMarkup.DEFINITION_END);

        // --- résumé
        if (entry.summary != null && !entry.summary.isEmpty()) {
            sb.append(DocumentationMarkup.CONTENT_START).append(prepare(entry.summary)).append(DocumentationMarkup.CONTENT_END);
        }

        // --- sections
        List<Sage4GLDocs.Section> rest = new ArrayList<>();
        if (syntax != null && !syntaxInDefinition) {
            rest.add(syntax);
        }
        for (String id : ORDER) {
            for (Sage4GLDocs.Section s : entry.sections()) {
                if (id.equals(s.id)) {
                    rest.add(s);
                }
            }
        }
        for (Sage4GLDocs.Section s : entry.sections()) {
            if (!"SYN".equals(s.id) && !ORDER.contains(s.id)) {
                rest.add(s);
            }
        }
        for (Sage4GLDocs.Section s : rest) {
            if (s.html == null || s.html.isEmpty()) {
                continue;
            }
            sb.append(DocumentationMarkup.CONTENT_START);
            if (s.title != null && !s.title.isEmpty()) {
                sb.append("<p><b>").append(escape(s.title)).append("</b></p>");
            }
            sb.append(prepare(s.html)).append(DocumentationMarkup.CONTENT_END);
        }

        // --- mots-clés associés (liens navigables dans la popup)
        List<String> links = new ArrayList<>();
        for (String relatedId : entry.related()) {
            Sage4GLDocs.Entry related = Sage4GLDocs.byId(relatedId);
            if (related != null) {
                links.add("<a href=\"" + LINK_PREFIX + escape(related.id()) + "\">" + escape(related.name()) + "</a>");
            }
        }
        if (!links.isEmpty()) {
            sb.append(DocumentationMarkup.CONTENT_START)
                    .append("<p><b>Mots-clés associés</b></p><p>").append(String.join(", ", links)).append("</p>")
                    .append(DocumentationMarkup.CONTENT_END);
        }

        // --- source
        String source = Sage4GLDocs.source();
        if (!source.isEmpty()) {
            sb.append("<div class='grayed'>").append(escape(source)).append("</div>");
        }
        return sb.append("</body></html>").toString();
    }

    /** Libellé court de la catégorie, pour le Quick Navigate Info. */
    static @NotNull String kindLabel(String kind) {
        if (kind == null) {
            return "";
        }
        return switch (kind) {
            case "function" -> "fonction";
            case "instruction" -> "instruction";
            case "variable" -> "variable système";
            case "error" -> "erreur";
            default -> "";
        };
    }

    private static String prepare(String html) {
        return html
                .replace("href=\"kw:", "href=\"" + LINK_PREFIX)
                .replace("<table>", "<table border='1' cellspacing='0' cellpadding='4'>");
    }

    private static boolean isSinglePre(String html) {
        String h = html.trim();
        return h.startsWith("<pre>") && h.endsWith("</pre>") && h.indexOf("<pre>", 1) < 0;
    }

    private static String innerOfPre(String html) {
        String h = html.trim();
        return h.substring("<pre>".length(), h.length() - "</pre>".length());
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
