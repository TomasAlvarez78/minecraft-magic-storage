package com.magicstorage.client.ui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Optional Mod Menu integration exposing {@link MagicStorageConfigScreen}.
 */
public final class MagicStorageModMenuApiImpl implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return MagicStorageConfigScreen::new;
    }
}
