/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client.modmenu;

import com.skript.chatwaypoint.client.modmenu.ConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration
implements ModMenuApi {
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::new;
    }
}

