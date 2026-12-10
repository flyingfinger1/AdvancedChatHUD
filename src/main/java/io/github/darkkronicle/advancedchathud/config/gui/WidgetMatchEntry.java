/*
 * Copyright (C) 2021 DarkKronicle
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.github.darkkronicle.advancedchathud.config.gui;

import fi.dy.masa.malilib.config.options.ConfigOptionList;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ConfigButtonOptionList;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.gui.wrappers.TextFieldType;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.util.StringUtils;
import io.github.darkkronicle.advancedchatcore.gui.WidgetConfigListEntry;
import io.github.darkkronicle.advancedchatcore.gui.buttons.NamedSimpleButton;
import io.github.darkkronicle.advancedchatcore.util.FindType;
import io.github.darkkronicle.advancedchatcore.util.TextUtil;
import io.github.darkkronicle.advancedchathud.config.Match;
import fi.dy.masa.malilib.render.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class WidgetMatchEntry extends WidgetConfigListEntry<Match> {

    private TextFieldWrapper<GuiTextFieldGeneric> name;
    private List<TextFieldWrapper<GuiTextFieldGeneric>> texts;
    private ConfigOptionList findType =
            new ConfigOptionList(
                    "advancedchathud.config.match.findtype",
                    FindType.LITERAL,
                    "advancedchathud.config.match.info.findtype");

    public WidgetMatchEntry(
            int x,
            int y,
            int width,
            int height,
            boolean isOdd,
            Match entry,
            int listIndex,
            WidgetListMatches parent) {
        super(x, y, width, height, isOdd, entry, listIndex);
        y += 1;
        int pos = x + width - 2;

        int removeWidth = 0;
        if (listIndex != 0) {
            // Always want one
            removeWidth = addButton(pos, y, "advancedchathud.config.match.remove", (button, mouseButton) -> {
                parent.tab.getMatches().remove(entry);
                parent.refreshEntries();
            }) + 1;
        }
        pos -= removeWidth;
        int findWidth = getFindTypeWidth();
        int nameWidth = width - findWidth - removeWidth;
        this.findType.setOptionListValue(entry.getFindType());
        ConfigButtonOptionList findType =
                new ConfigButtonOptionList(pos - findWidth, y, findWidth, 20, this.findType);
        this.addButton(
                findType,
                (button, mouseButton) -> {
                    entry.setFindType((FindType) this.findType.getOptionListValue());
                    return true;
                });

        pos -= findWidth + 1;
        // MaLiLib's TextFieldWrapper uses the TextFieldType enum as shared, mutable state: its
        // constructor ratchets the type's max length DOWN to the smallest field ever wrapped with it,
        // and validates the value against it ("Invalid Length [> N]"). A short field elsewhere had
        // dragged the shared STRING type down to 12, so long match patterns got truncated and flagged
        // invalid. The 12 is unintended corruption, not a value anything relies on (fields that need a
        // short limit set their own), so restore STRING to MaLiLib's own default (256). We create the
        // field (default length 256) and wrap it while both are 256 — so no clamp or down-mutation
        // happens — then raise the field's own limit so long patterns are never truncated. (The 256
        // validation only warns, never cuts, and match patterns are far shorter than that anyway.)
        TextFieldType.STRING.setMaxLength(256);
        GuiTextFieldGeneric nameField = new GuiTextFieldGeneric(pos - nameWidth, y, nameWidth, 20, Minecraft.getInstance().font);
        name = new TextFieldWrapper<>(nameField, new SaveListener(this), TextFieldType.STRING);
        nameField.setMaxLength(64000);
        nameField.setValue(entry.getPattern());
        parent.addTextField(name);
        texts = new ArrayList<>();
        texts.add(name);
    }

    private static int getFindTypeWidth() {
        List<String> translations = new ArrayList<>();
        for (FindType f : FindType.values()) {
            translations.add(f.getDisplayName());
        }
        return TextUtil.getMaxLengthTranslation(translations) + 10;
    }

    @Override
    public List<TextFieldWrapper<GuiTextFieldGeneric>> getTextFields() {
        return texts;
    }

    @Override
    public void renderEntry(GuiContext ctx, int mouseX, int mouseY, boolean selected) {}

    @Override
    public String getName() {
        return null;
    }

    public void save() {
        entry.setPattern(name.textField().getValue());
    }

    private static class SaveListener implements ITextFieldListener<GuiTextFieldGeneric> {

        private final WidgetMatchEntry parent;

        public SaveListener(WidgetMatchEntry parent) {
            this.parent = parent;
        }

        @Override
        public boolean onTextChange(GuiTextFieldGeneric textField) {
            parent.entry.setPattern(textField.getValue());
            return false;
        }
    }

    protected int addButton(int x, int y, String translation, IButtonActionListener listener) {
        ButtonGeneric button =
                new NamedSimpleButton(x, y, StringUtils.translate(translation), false);
        this.addButton(button, listener);
        return button.getWidth();
    }
}
