package com.kmelicode.fourgl.editor;

import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.openapi.options.colors.AttributesDescriptor;
import com.intellij.openapi.options.colors.ColorDescriptor;
import com.intellij.openapi.options.colors.ColorSettingsPage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Icon;
import java.util.Map;

import static com.kmelicode.fourgl.editor.Sage4GLSyntaxHighlighter.*;

public final class Sage4GLColorSettingsPage implements ColorSettingsPage {
    private static final AttributesDescriptor[] DESCRIPTORS = {
            new AttributesDescriptor("Keywords / group 1 (light)", KEYWORD_1),
            new AttributesDescriptor("Keywords / group 2 (light)", KEYWORD_2),
            new AttributesDescriptor("Keywords / group 3 (light)", KEYWORD_3),
            new AttributesDescriptor("Keywords / group 4 (light)", KEYWORD_4),
            new AttributesDescriptor("Line comments (light)", LINE_COMMENT),
            new AttributesDescriptor("Numbers (light)", NUMBER),
            new AttributesDescriptor("Operators (light)", OPERATOR),
            new AttributesDescriptor("Square brackets (light)", SQUARE_BRACKET),
            new AttributesDescriptor("Double-quoted strings (light)", DOUBLE_QUOTED_STRING),
            new AttributesDescriptor("Single-quoted strings (light)", SINGLE_QUOTED_STRING),
            new AttributesDescriptor("Keywords / group 1 (dark)", KEYWORD_1_DARK),
            new AttributesDescriptor("Keywords / group 2 (dark)", KEYWORD_2_DARK),
            new AttributesDescriptor("Keywords / group 3 (dark)", KEYWORD_3_DARK),
            new AttributesDescriptor("Keywords / group 4 (dark)", KEYWORD_4_DARK),
            new AttributesDescriptor("Line comments (dark)", LINE_COMMENT_DARK),
            new AttributesDescriptor("Numbers (dark)", NUMBER_DARK),
            new AttributesDescriptor("Operators (dark)", OPERATOR_DARK),
            new AttributesDescriptor("Square brackets (dark)", SQUARE_BRACKET_DARK),
            new AttributesDescriptor("Double-quoted strings (dark)", DOUBLE_QUOTED_STRING_DARK),
            new AttributesDescriptor("Single-quoted strings (dark)", SINGLE_QUOTED_STRING_DARK)
    };

    @Override
    public @Nullable Icon getIcon() {
        return null;
    }

    @Override
    public @NotNull SyntaxHighlighter getHighlighter() {
        return new Sage4GLSyntaxHighlighter();
    }

    @Override
    public @NotNull String getDisplayName() {
        return "4GL";
    }

    @Override
    public @NotNull AttributesDescriptor[] getAttributeDescriptors() {
        return DESCRIPTORS;
    }

    @Override
    public @NotNull ColorDescriptor[] getColorDescriptors() {
        return ColorDescriptor.EMPTY_ARRAY;
    }

    @Override
    public @NotNull String getDemoText() {
        return "# Commentaire Sage X3\n" +
                "Subprog EXEMPLE(CODE)\n" +
                "  Local Integer COMPTE : COMPTE = 42\n" +
                "  If COMPTE > 0\n" +
                "    Infbox \"Traitement en cours\"\n" +
                "  Endif\n" +
                "End";
    }

    @Override
    public @Nullable Map<String, TextAttributesKey> getAdditionalHighlightingTagToDescriptorMap() {
        return null;
    }
}
