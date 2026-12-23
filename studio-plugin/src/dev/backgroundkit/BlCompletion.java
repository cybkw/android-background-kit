package dev.backgroundkit;

import com.intellij.codeInsight.completion.*;
import com.intellij.codeInsight.lookup.*;
import com.intellij.openapi.project.DumbAware;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.xml.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

// 系统 View 的 styleable 属于 framework。仅在布局属性名称处补充 res-auto 候选。
public final class BlCompletion extends CompletionContributor implements DumbAware {
    private static final String AUTO = "http://schemas.android.com/apk/res-auto";
    private static final List<String> NAMES = load();

    private static List<String> load() {
        try (var stream = BlCompletion.class.getResourceAsStream("/background-kit-attributes.txt")) {
            if (stream == null) throw new IllegalStateException("Missing attribute list");
            return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override public boolean invokeAutoPopup(com.intellij.psi.PsiElement position, char typed) {
        return typed == ':' && (position.getText().endsWith("bl:") || position.getText().equals("bl"));
    }

    @Override public void fillCompletionVariants(CompletionParameters parameters, CompletionResultSet result) {
        if (parameters.getCompletionType() != CompletionType.BASIC) return;
        var file = parameters.getOriginalFile().getVirtualFile();
        if (file == null || file.getParent() == null || !file.getParent().getName().matches("layout(-.*)?")) return;
        var pos = parameters.getPosition();
        var attr = PsiTreeUtil.getParentOfType(pos, XmlAttribute.class);
        if (attr == null || !(attr.getParent() instanceof XmlTag tag)) return;
        int end = parameters.getOffset();
        var document = parameters.getEditor().getDocument();
        int start = attr.getTextOffset();
        if (start < 0 || end <= start || end > document.getTextLength()) return;
        String typed = document.getCharsSequence().subSequence(start, end).toString();
        if (!typed.matches("[a-zA-Z_][a-zA-Z_0-9.-]*:[a-zA-Z_0-9]*")) return;
        String prefix = typed.substring(0, typed.indexOf(':'));
        String namespace = tag.getNamespaceByPrefix(prefix);
        // 已有 app 命名空间时，允许直接键入 bl:，选择后写回合法的 app:bl_*。
        boolean shorthand = prefix.equals("bl") && namespace.isEmpty() && AUTO.equals(tag.getNamespaceByPrefix("app"));
        if (!shorthand && !AUTO.equals(namespace)) return;
        String local = typed.substring(prefix.length() + 1);
        if (!prefix.equals("bl") && !local.startsWith("bl")) return;
        var matches = result.withPrefixMatcher(local);
        for (String name : NAMES) {
            if (tag.getAttribute(name, AUTO) != null) continue;
            if (name.contains("button_drawable") && !tag.getName().endsWith("CheckBox")
                    && !tag.getName().endsWith("RadioButton")) continue;
            var item = LookupElementBuilder.create(name).withLookupString(name.substring(3)).withTypeText("Background Kit")
                .withInsertHandler((ctx, element) -> {
                    var doc = ctx.getDocument();
                    if (shorthand) {
                        int from = ctx.getStartOffset();
                        doc.replaceString(from - 3, from, "app:");
                    }
                    int offset = ctx.getTailOffset();
                    int next = offset;
                    while (next < doc.getTextLength() && Character.isWhitespace(doc.getCharsSequence().charAt(next))) next++;
                    if (next < doc.getTextLength() && doc.getCharsSequence().charAt(next) == '=') return;
                    doc.insertString(offset, "=\"\"");
                    ctx.getEditor().getCaretModel().moveToOffset(offset + 2);
                });
            matches.addElement(item);
        }
    }
}
