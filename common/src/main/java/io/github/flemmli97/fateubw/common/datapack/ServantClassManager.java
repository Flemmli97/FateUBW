package io.github.flemmli97.fateubw.common.datapack;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.api.datapack.ServantClass;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public class ServantClassManager extends SimpleJsonResourceReloadListener implements ListenerExtension {

    public static final ResourceLocation ID = Fate.modRes("servant_class");
    public static final String DIRECTORY = String.format("%s/%s", ID.getNamespace(), ID.getPath());
    private static final Gson GSON = new GsonBuilder().create();

    private Map<ResourceLocation, ServantClass> classes = ImmutableMap.of();

    private HolderLookup.Provider provider;

    public ServantClassManager() {
        super(GSON, DIRECTORY);
    }

    public ServantClass get(ResourceLocation id) {
        return this.classes.getOrDefault(id, ServantClass.DEFAULT);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> data, ResourceManager manager, ProfilerFiller profiler) {
        ImmutableMap.Builder<ResourceLocation, ServantClass> builder = ImmutableMap.builder();
        DynamicOps<JsonElement> ops = this.provider.createSerializationContext(JsonOps.INSTANCE);
        data.forEach((fres, el) -> {
            try {
                builder.put(fres, ServantClass.CODEC.parse(ops, el).getOrThrow());
            } catch (Exception ex) {
                Fate.LOGGER.error("Couldn't parse servant class properties json {} {}", fres, ex, ex.fillInStackTrace());
            }
        });
        this.classes = builder.build();
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void insertRegistryAccess(HolderLookup.Provider provider) {
        this.provider = provider;
    }
}
