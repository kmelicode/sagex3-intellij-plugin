package com.kmelicode.fourgl.formatting;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiFile;
import com.intellij.psi.codeStyle.CodeStyleSettings;
import com.intellij.psi.codeStyle.CodeStyleSettingsManager;
import com.kmelicode.fourgl.language.Sage4GLLanguage;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class Sage4GLReformatAction extends AnAction {
    static final String ACTION_ID = "com.kmelicode.fourgl.reformat";

    public Sage4GLReformatAction() {
        super("Reformat 4GL File");
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        PsiFile file = event.getData(CommonDataKeys.PSI_FILE);
        if (editor == null || file == null || !file.getLanguage().isKindOf(Sage4GLLanguage.INSTANCE)) {
            return;
        }

        Document document = editor.getDocument();
        String formattedText = reformat(document, file);
        if (formattedText.equals(document.getText())) {
            return;
        }

        WriteCommandAction.runWriteCommandAction(file.getProject(), () -> document.setText(formattedText));
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    @Override
    public void update(@NotNull AnActionEvent event) {
        PsiFile file = event.getData(CommonDataKeys.PSI_FILE);
        boolean available = file != null && file.getLanguage().isKindOf(Sage4GLLanguage.INSTANCE);
        event.getPresentation().setEnabledAndVisible(available);
    }

    private static @NotNull String reformat(@NotNull Document document, @NotNull PsiFile file) {
        String originalText = document.getText();
        List<String> lines = new ArrayList<>(document.getLineCount());
        List<String> separators = new ArrayList<>(document.getLineCount());
        for (int lineNumber = 0; lineNumber < document.getLineCount(); lineNumber++) {
            int lineStart = document.getLineStartOffset(lineNumber);
            int lineEnd = document.getLineEndOffset(lineNumber);
            lines.add(originalText.substring(lineStart, lineEnd));

            int separatorEnd = lineEnd + document.getLineSeparatorLength(lineNumber);
            separators.add(originalText.substring(lineEnd, separatorEnd));
        }

        List<Integer> indentLevels = Sage4GLIndentation.calculateIndentLevels(lines);
        CodeStyleSettings settings = CodeStyleSettingsManager.getInstance(file.getProject()).getCurrentSettings();
        int indentSize = Math.max(1, settings.getIndentOptions(file.getFileType()).INDENT_SIZE);
        StringBuilder formatted = new StringBuilder(originalText.length());
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int contentStart = 0;
            while (contentStart < line.length() && Character.isWhitespace(line.charAt(contentStart))) {
                contentStart++;
            }

            String content = line.substring(contentStart);
            if (!content.isEmpty()) {
                formatted.append(" ".repeat(indentLevels.get(i) * indentSize));
                formatted.append(content);
            }
            formatted.append(separators.get(i));
        }
        return formatted.toString();
    }
}
