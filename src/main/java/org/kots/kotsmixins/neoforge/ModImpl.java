package org.kots.kotsmixins.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.kots.kotsmixins.KOTSMixins;
import org.kots.kotsmixins.compat.createbeyond.CreateBeyondStockFix;
import org.kots.kotsmixins.config.ConfigManager;
import org.kots.kotsmixins.reference.ModReference;

@Mod(KOTSMixins.MOD_ID)
public class ModImpl {
    public ModImpl(IEventBus modEventBus) {
        if (ConfigManager.getCommon().createBeyondStockFix
                && ModReference.has(ModReference.CREATE)
                && ModReference.has(ModReference.BEYOND_DIMENSIONS)) {
            CreateBeyondStockFix.register(modEventBus);
        }
    }
}
