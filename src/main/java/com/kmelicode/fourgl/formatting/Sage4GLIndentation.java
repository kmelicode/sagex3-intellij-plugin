package com.kmelicode.fourgl.formatting;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

final class Sage4GLIndentation {
    private static final String SUBPROGRAM = "SUBPROGRAM";
    private static final String IF = "IF";
    private static final String CASE = "CASE";
    private static final String FOR = "FOR";
    private static final String WHILE = "WHILE";
    private static final String REPEAT = "REPEAT";
    private static final String WHEN = "WHEN";

    private Sage4GLIndentation() {
    }

    static List<Integer> calculateIndentLevels(List<String> lines) {
        List<Integer> levels = new ArrayList<>(lines.size());
        Deque<String> blocks = new ArrayDeque<>();

        for (String line : lines) {
            List<String> words = wordsIn(line);
            if (words.isEmpty()) {
                levels.add(blocks.size());
                continue;
            }

            for (int i = 0; i < words.size(); i++) {
                String word = words.get(i).toUpperCase(Locale.ROOT);
                if (i == 0) {
                    prepareLine(word, blocks);
                    levels.add(blocks.size());
                    if (opensBlock(word) || "ELSE".equals(word) || "ELSIF".equals(word) || "WHEN".equals(word)) {
                        applyWord(word, blocks);
                    }
                } else {
                    applyWord(word, blocks);
                }
            }
        }

        return levels;
    }

    private static void prepareLine(String word, Deque<String> blocks) {
        switch (word) {
            case "ELSE", "ELSIF" -> removeMatching(blocks, IF);
            case "WHEN" -> {
                if (!blocks.isEmpty() && WHEN.equals(blocks.peek())) {
                    blocks.pop();
                }
            }
            case "ENDIF" -> removeMatching(blocks, IF);
            case "ENDCASE" -> removeMatching(blocks, CASE);
            case "NEXT" -> removeMatching(blocks, FOR);
            case "WEND" -> removeMatching(blocks, WHILE);
            case "UNTIL" -> removeMatching(blocks, REPEAT);
            case "END" -> removeMatching(blocks, SUBPROGRAM);
            default -> {
            }
        }
    }

    private static void applyWord(String word, Deque<String> blocks) {
        switch (word) {
            case "SUBPROG", "FUNPROG" -> blocks.push(SUBPROGRAM);
            case "IF" -> blocks.push(IF);
            case "CASE" -> blocks.push(CASE);
            case "FOR" -> blocks.push(FOR);
            case "WHILE" -> blocks.push(WHILE);
            case "REPEAT" -> blocks.push(REPEAT);
            case "ELSE", "ELSIF" -> blocks.push(IF);
            case "WHEN" -> {
                if (blocks.contains(CASE)) {
                    blocks.push(WHEN);
                }
            }
            case "ENDIF" -> removeMatching(blocks, IF);
            case "ENDCASE" -> removeMatching(blocks, CASE);
            case "NEXT" -> removeMatching(blocks, FOR);
            case "WEND" -> removeMatching(blocks, WHILE);
            case "UNTIL" -> removeMatching(blocks, REPEAT);
            case "END" -> removeMatching(blocks, SUBPROGRAM);
            default -> {
            }
        }
    }

    private static void removeMatching(Deque<String> blocks, String expected) {
        if (!blocks.contains(expected)) {
            return;
        }
        while (!blocks.isEmpty()) {
            if (expected.equals(blocks.pop())) {
                return;
            }
        }
    }

    private static boolean opensBlock(String word) {
        return switch (word) {
            case "SUBPROG", "FUNPROG", "IF", "CASE", "FOR", "WHILE", "REPEAT" -> true;
            default -> false;
        };
    }

    private static List<String> wordsIn(String line) {
        List<String> words = new ArrayList<>();
        if (line.stripLeading().startsWith("$$")) {
            return words;
        }

        char quote = 0;
        for (int offset = 0; offset < line.length();) {
            char current = line.charAt(offset);
            if (quote != 0) {
                if (current == '\\' && offset + 1 < line.length()) {
                    offset += 2;
                } else if (current == quote) {
                    if (offset + 1 < line.length() && line.charAt(offset + 1) == quote) {
                        offset += 2;
                    } else {
                        quote = 0;
                        offset++;
                    }
                } else {
                    offset++;
                }
            } else if (current == '#') {
                break;
            } else if (current == '"' || current == '\'') {
                quote = current;
                offset++;
            } else if (Character.isLetter(current) || current == '_') {
                int start = offset++;
                while (offset < line.length()) {
                    char next = line.charAt(offset);
                    if (!Character.isLetterOrDigit(next) && next != '_') {
                        break;
                    }
                    offset++;
                }
                words.add(line.substring(start, offset));
            } else {
                offset++;
            }
        }
        return words;
    }
}
