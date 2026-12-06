package io.github.flemmli97.fateubw.common.datapack;

import io.github.flemmli97.fateubw.common.loot.GrailLootTable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class DatapackHandler {

    public static final GrailLootManager LOOT_TABLES = new GrailLootManager();
    public static final EntityPropsManager SERVANT_PROPS = new EntityPropsManager();
    private static final ServantClassManager SERVANT_CLASSES = new ServantClassManager();

    public static void addListeners(Consumer<ListenerExtension> cons) {
        cons.accept(LOOT_TABLES);
        cons.accept(SERVANT_PROPS);
        cons.accept(SERVANT_CLASSES);
    }

    public static Optional<GrailLootTable> getLootTable(ResourceLocation res) {
        return Optional.ofNullable(LOOT_TABLES.get(res));
    }

    public static Collection<ResourceLocation> getAllTables() {
        return LOOT_TABLES.getAll();
    }

    public static Map<ResourceLocation, Component> getTablesForClient() {
        return LOOT_TABLES.clientTableMap();
    }

    public static ServantClassManager getServantClasses() {
        return SERVANT_CLASSES;
    }
}
