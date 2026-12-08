package com.example.crimsonstorm;

import com.example.crimsonstorm.ability.CrimsonTimeStop;
import com.example.crimsonstorm.item.CrimsonGauntletItem;
import com.example.crimsonstorm.network.CrimsonNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrimsonStormMod implements ModInitializer {
    public static final String MOD_ID = "crimsonstorm";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item CRIMSON_GAUNTLET = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "crimson_gauntlet"),
            new CrimsonGauntletItem(new Item.Settings().maxCount(1).fireproof().rarity(Rarity.EPIC))
    );

    @Override
    public void onInitialize() {
        CrimsonNetworking.registerPayloads();
        CrimsonNetworking.registerServerReceivers();
        CrimsonTimeStop.init();

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(CRIMSON_GAUNTLET);
        });

        LOGGER.info("Crimson Storm v4 initialized with 3D Gauntlet & 10s Crimson Time Stop!");
    }
}
