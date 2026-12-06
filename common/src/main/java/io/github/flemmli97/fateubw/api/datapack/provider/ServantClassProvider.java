package io.github.flemmli97.fateubw.api.datapack.provider;

import io.github.flemmli97.fateubw.api.datapack.ServantClass;
import io.github.flemmli97.fateubw.common.datapack.ServantClassManager;
import io.github.flemmli97.tenshilib.common.data.provider.CodecBasedProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.concurrent.CompletableFuture;

public abstract class ServantClassProvider extends CodecBasedProvider<ServantClass> {

    public ServantClassProvider(PackOutput output, String modid, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, PackOutput.Target.DATA_PACK, modid, ServantClassManager.DIRECTORY, ServantClass.CODEC, provider);
    }

    public void addProperties(ResourceLocation id, ServantClass servantClass) {
        this.contents.put(id, servantClass);
    }
}