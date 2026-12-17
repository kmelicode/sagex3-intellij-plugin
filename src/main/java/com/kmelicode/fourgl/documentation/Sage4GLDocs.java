package com.kmelicode.fourgl.documentation;

import com.intellij.openapi.diagnostic.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Base de documentation L4G, chargée une seule fois (paresseusement) depuis
 * {@code /docs/manual.json}. Ce fichier est généré à partir du CHM
 * par {@code convert_l4g.py}.
 */
final class Sage4GLDocs {
    private static final Logger LOG = Logger.getInstance(Sage4GLDocs.class);
    private static final String RESOURCE = "/docs/manual.json";

    /** Une entrée de documentation (un mot-clé, une fonction, une variable, une erreur...). */
    static final class Entry {
        String id;           // clé stable, en majuscules (nom de page du CHM)
        String name;         // nom d'affichage, ex. "CloseFile"
        String kind;         // function | instruction | variable | error | other
        String[] aliases;    // autres noms qui doivent mener à cette entrée
        String brief;        // résumé en texte brut (une phrase)
        String summary;      // résumé en HTML
        Section[] sections;  // SYN, PAM, EXM, DSC, REM, EVO, ERA...
        String[] related;    // ids d'entrées associées

        @NotNull String id() { return id == null ? "" : id; }
        @NotNull String name() { return name == null ? id() : name; }
        @NotNull Section[] sections() { return sections == null ? new Section[0] : sections; }
        @NotNull String[] related() { return related == null ? new String[0] : related; }

        @Nullable Section section(@NotNull String sectionId) {
            for (Section s : sections()) {
                if (sectionId.equals(s.id)) {
                    return s;
                }
            }
            return null;
        }
    }

    static final class Section {
        String id;
        String title;
        String html;
    }

    private static final class Index {
        final String source;
        final Map<String, Entry> byKey;
        final Map<String, Entry> byId;

        Index(String source, Map<String, Entry> byKey, Map<String, Entry> byId) {
            this.source = source;
            this.byKey = byKey;
            this.byId = byId;
        }
    }

    private static final class Holder {
        static final Index INDEX = load();
    }

    private Sage4GLDocs() {
    }

    /** Cherche l'entrée correspondant au texte d'un mot-clé (insensible à la casse). */
    static @Nullable Entry find(@Nullable String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return null;
        }
        String key = keyword.toUpperCase(Locale.ROOT);
        Entry entry = Holder.INDEX.byKey.get(key);
        if (entry == null && key.endsWith("$$")) {
            entry = Holder.INDEX.byKey.get(key.substring(0, key.length() - 1));
        }
        return entry;
    }

    static @Nullable Entry byId(@Nullable String id) {
        return id == null ? null : Holder.INDEX.byId.get(id.toUpperCase(Locale.ROOT));
    }

    static @NotNull String source() {
        return Holder.INDEX.source;
    }

    private static Index load() {
        Map<String, Entry> byKey = new HashMap<>();
        Map<String, Entry> byId = new HashMap<>();
        String source = "";
        LOG.info("Loading Sage 4GL documentation resource: " + RESOURCE);
        try (InputStream input = Sage4GLDocs.class.getResourceAsStream(RESOURCE)) {
            if (input == null) {
                LOG.warn("Ressource de documentation introuvable : " + RESOURCE);
                addBuiltinEntries(byId, byKey);
                return new Index(source, Map.copyOf(byKey), Map.copyOf(byId));
            }
            String text = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            Map<String, Object> root = asMap(new MiniJson(text).parse());
            source = str(root.get("source"));
            for (Object o : asList(root.get("entries"))) {
                Entry e = toEntry(asMap(o));
                byId.put(e.id().toUpperCase(Locale.ROOT), e);
                byKey.putIfAbsent(e.id().toUpperCase(Locale.ROOT), e);
                byKey.putIfAbsent(e.name().toUpperCase(Locale.ROOT), e);
            }
            addBuiltinEntries(byId, byKey);
            // alias : après les noms principaux, sans les écraser
            for (Entry e : new ArrayList<>(byId.values())) {
                if (e.aliases != null) {
                    for (String alias : e.aliases) {
                        byKey.putIfAbsent(alias.toUpperCase(Locale.ROOT), e);
                    }
                }
            }
            LOG.info("Sage 4GL documentation loaded: resource=" + RESOURCE
                    + ", source='" + source + "', entries=" + byId.size() + ", lookup keys=" + byKey.size());
        } catch (IOException | RuntimeException | LinkageError exception) {
            LOG.warn("Impossible de charger la documentation Sage 4GL (" + RESOURCE + ")", exception);
        }
        return new Index(source, Map.copyOf(byKey), Map.copyOf(byId));
    }

    private static void addBuiltinEntries(Map<String, Entry> byId, Map<String, Entry> byKey) {
        addBuiltinEntry(byId, byKey, "SUBPROG", "Subprog",
                "Déclare un sous-programme L4G, invoqué par l'instruction Call.",
                "<p>Déclare un sous-programme L4G. Son nom peut être atteint depuis un appel <b>Call</b>.</p>");
        addBuiltinEntry(byId, byKey, "FUNPROG", "Funprog",
                "Déclare un sous-programme L4G qui renvoie une valeur.",
                "<p>Déclare un sous-programme L4G qui renvoie une valeur à l'appelant.</p>");
    }

    private static void addBuiltinEntry(Map<String, Entry> byId, Map<String, Entry> byKey,
                                        String id, String name, String brief, String summary) {
        String key = id.toUpperCase(Locale.ROOT);
        if (byKey.containsKey(key)) {
            return;
        }
        Entry entry = new Entry();
        entry.id = id;
        entry.name = name;
        entry.kind = "instruction";
        entry.brief = brief;
        entry.summary = summary;
        entry.sections = new Section[0];
        byId.putIfAbsent(key, entry);
        byKey.putIfAbsent(key, entry);
        byKey.putIfAbsent(name.toUpperCase(Locale.ROOT), entry);
    }

    private static Entry toEntry(Map<String, Object> m) {
        Entry e = new Entry();
        e.id = str(m.get("id"));
        e.name = str(m.get("name"));
        e.kind = str(m.get("kind"));
        e.brief = str(m.get("brief"));
        e.summary = str(m.get("summary"));
        e.aliases = strings(m.get("aliases"));
        e.related = strings(m.get("related"));
        List<Section> sections = new ArrayList<>();
        for (Object o : asList(m.get("sections"))) {
            Map<String, Object> sm = asMap(o);
            Section sec = new Section();
            sec.id = str(sm.get("id"));
            sec.title = str(sm.get("title"));
            sec.html = str(sm.get("html"));
            sections.add(sec);
        }
        e.sections = sections.toArray(new Section[0]);
        return e;
    }

    private static @Nullable String str(@Nullable Object o) {
        return o instanceof String ? (String) o : null;
    }

    private static String[] strings(@Nullable Object o) {
        List<String> out = new ArrayList<>();
        for (Object item : asList(o)) {
            if (item instanceof String) {
                out.add((String) item);
            }
        }
        return out.toArray(new String[0]);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(@Nullable Object o) {
        return o instanceof Map ? (Map<String, Object>) o : new LinkedHashMap<>();
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(@Nullable Object o) {
        return o instanceof List ? (List<Object>) o : new ArrayList<>();
    }

    /** Parseur JSON minimal (sans dépendance) : objets, tableaux, chaînes, nombres, booléens, null. */
    private static final class MiniJson {
        private final String s;
        private int i;

        MiniJson(String s) {
            this.s = s;
        }

        Object parse() {
            return value();
        }

        private void skip() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }

        private Object value() {
            skip();
            char c = s.charAt(i);
            switch (c) {
                case '{':
                    return object();
                case '[':
                    return array();
                case '"':
                    return string();
                case 't':
                    i += 4;
                    return Boolean.TRUE;
                case 'f':
                    i += 5;
                    return Boolean.FALSE;
                case 'n':
                    i += 4;
                    return null;
                default:
                    return number();
            }
        }

        private Map<String, Object> object() {
            Map<String, Object> m = new LinkedHashMap<>();
            i++; // {
            skip();
            if (s.charAt(i) == '}') {
                i++;
                return m;
            }
            while (true) {
                skip();
                String key = string();
                skip();
                i++; // :
                m.put(key, value());
                skip();
                if (s.charAt(i++) == '}') {
                    return m;
                }
            }
        }

        private List<Object> array() {
            List<Object> l = new ArrayList<>();
            i++; // [
            skip();
            if (s.charAt(i) == ']') {
                i++;
                return l;
            }
            while (true) {
                l.add(value());
                skip();
                if (s.charAt(i++) == ']') {
                    return l;
                }
            }
        }

        private String string() {
            StringBuilder sb = new StringBuilder();
            i++; // "
            while (true) {
                char c = s.charAt(i++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case 'r': sb.append('\r'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'u':
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                        break;
                    default: sb.append(e); // \\ \" \/
                }
            }
        }

        private Object number() {
            int start = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            return Double.valueOf(s.substring(start, i));
        }
    }
}