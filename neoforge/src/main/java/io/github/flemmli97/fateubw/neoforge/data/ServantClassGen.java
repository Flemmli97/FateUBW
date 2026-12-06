package io.github.flemmli97.fateubw.neoforge.data;

import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.api.datapack.ServantClass;
import io.github.flemmli97.fateubw.api.datapack.provider.ServantClassProvider;
import io.github.flemmli97.fateubw.common.lib.BuiltinServantClasses;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ServantClassGen extends ServantClassProvider {

    public ServantClassGen(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, Fate.MODID, provider);
    }

    @Override
    protected void add(HolderLookup.Provider provider) {
        this.addProperties(BuiltinServantClasses.SABER, ServantClass.from(
                Set.of(BuiltinServantClasses.LANCER, BuiltinServantClasses.BERSERKER),
                Set.of(BuiltinServantClasses.ARCHER)));
        this.addProperties(BuiltinServantClasses.LANCER, ServantClass.from(
                Set.of(BuiltinServantClasses.ARCHER, BuiltinServantClasses.BERSERKER),
                Set.of(BuiltinServantClasses.SABER)));
        this.addProperties(BuiltinServantClasses.ARCHER, ServantClass.from(
                Set.of(BuiltinServantClasses.SABER, BuiltinServantClasses.BERSERKER),
                Set.of(BuiltinServantClasses.LANCER)));
        this.addProperties(BuiltinServantClasses.CASTER, ServantClass.from(
                Set.of(BuiltinServantClasses.ASSASSIN, BuiltinServantClasses.BERSERKER),
                Set.of(BuiltinServantClasses.RIDER)));
        this.addProperties(BuiltinServantClasses.RIDER, ServantClass.from(
                Set.of(BuiltinServantClasses.CASTER, BuiltinServantClasses.BERSERKER),
                Set.of(BuiltinServantClasses.ASSASSIN)));
        this.addProperties(BuiltinServantClasses.ASSASSIN, ServantClass.from(
                Set.of(BuiltinServantClasses.RIDER, BuiltinServantClasses.BERSERKER),
                Set.of(BuiltinServantClasses.CASTER)));
        this.addProperties(BuiltinServantClasses.BERSERKER, ServantClass.from(
                Set.of(BuiltinServantClasses.SABER, BuiltinServantClasses.LANCER, BuiltinServantClasses.ARCHER,
                        BuiltinServantClasses.CASTER, BuiltinServantClasses.RIDER, BuiltinServantClasses.ASSASSIN,
                        BuiltinServantClasses.BERSERKER),
                Set.of()));
    }
}
