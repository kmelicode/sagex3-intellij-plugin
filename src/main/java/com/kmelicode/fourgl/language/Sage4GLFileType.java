package com.kmelicode.fourgl.language;

import com.intellij.openapi.fileTypes.LanguageFileType;
import com.intellij.openapi.util.IconLoader;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public final class Sage4GLFileType extends LanguageFileType {
    public static final Sage4GLFileType INSTANCE = new Sage4GLFileType();

    private Sage4GLFileType() {
        super(Sage4GLLanguage.INSTANCE);
    }

    @Override
    public @NotNull String getName() {
        return "4GL";
    }

    @Override
    public @NotNull String getDescription() {
        return "4GL source file";
    }

    @Override
    public @NotNull String getDefaultExtension() {
        return "src";
    }

    @Override
    public @NotNull Icon getIcon() {
        return IconLoader.getIcon("/icons/sage4gl.svg", Sage4GLFileType.class);
    }
}
