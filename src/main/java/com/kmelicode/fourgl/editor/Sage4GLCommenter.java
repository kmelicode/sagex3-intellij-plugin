package com.kmelicode.fourgl.editor;

import com.intellij.lang.Commenter;
import org.jetbrains.annotations.Nullable;

public final class Sage4GLCommenter implements Commenter {
    @Override
    public String getLineCommentPrefix() {
        return "#";
    }

    @Override
    public @Nullable String getBlockCommentPrefix() {
        return null;
    }

    @Override
    public @Nullable String getBlockCommentSuffix() {
        return null;
    }

    @Override
    public @Nullable String getCommentedBlockCommentPrefix() {
        return null;
    }

    @Override
    public @Nullable String getCommentedBlockCommentSuffix() {
        return null;
    }
}
