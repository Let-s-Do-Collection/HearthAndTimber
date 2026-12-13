package net.satisfy.hearth_and_timber.neoforge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.satisfy.foundation.client.gui.LetsDoConfigScreen;
import net.satisfy.hearth_and_timber.HearthAndTimber;

@Mod(value = HearthAndTimber.MOD_ID, dist = Dist.CLIENT)
public class HearthAndTimberNeoForgeClientMod {
    public HearthAndTimberNeoForgeClientMod(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> new LetsDoConfigScreen(parent, HearthAndTimber.MOD_ID, screen -> new ConfigurationScreen(modContainer, screen)));
    }
}
