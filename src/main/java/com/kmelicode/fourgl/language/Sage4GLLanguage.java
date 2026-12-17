package com.kmelicode.fourgl.language;

import com.intellij.lang.Language;

public final class Sage4GLLanguage extends Language {
    public static final Sage4GLLanguage INSTANCE = new Sage4GLLanguage();

    private Sage4GLLanguage() {
        super("4GL");
    }
}
