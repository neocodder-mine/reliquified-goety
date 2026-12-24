package org.mirror.relicgoety;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = ReliquifiedGoety.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BackportCheck {
    @SubscribeEvent
    public static void verify(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            int abilities = 0, stats = 0, modifiers = 0;
            for (var entry : ReliquifiedGoety.ITEMS.getEntries()) {
                var relic = (ResearchRelicItem) entry.get();
                var stack = relic.getDefaultInstance();
                int max = relic.getLevelingData().getMaxLevel();
                check(!relic.isFlawless(stack), entry.getId() + " has a golden default model");
                for (var ability : relic.getAbilitiesData().getAbilities().values()) {
                    for (var stat : ability.getStats().entrySet()) {
                        relic.setAbilityValue(stack, ability.getId(), stat.getKey(), stat.getValue().getInitialValue().getValue());
                    }
                }
                check(!relic.isFlawless(stack), entry.getId() + " is golden at level zero with perfect rolls");
                relic.addLevel(stack, max);
                check(!relic.isFlawless(stack), entry.getId() + " is golden with no points spent");
                int budget = relic.getPoints(stack);
                for (var ability : relic.getAbilitiesData().getAbilities().values()) {
                    String id = ability.getId();
                    int limit = ability.getMaxLevel();
                    budget -= limit * ability.getRequiredPoints();
                    relic.setAbilityPoints(stack, id, limit);
                    check(relic.isAbilityMaxLevel(stack, id), entry.getId() + "/" + id);
                    for (String stat : ability.getStats().keySet()) {
                        double value = relic.getAbilityValue(stack, id, stat);
                        check(Double.isFinite(value) && value > 0, entry.getId() + "/" + stat + " = " + value);
                        stats++;
                    }
                    abilities++;
                }
                check(relic.isFlawless(stack), entry.getId() + " has no golden model at full progression, quality " + relic.getRelicQuality(stack));
                check(budget == 0, entry.getId() + " has " + budget + " unallocated points");
            }
            var files = new java.io.File("../src/main/resources/data/relicgoety/loot_modifiers").listFiles();
            for (var file : files) {
                try (var reader = java.nio.file.Files.newBufferedReader(file.toPath())) {
                    IGlobalLootModifier.DIRECT_CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                            .getOrThrow(false, error -> { throw new IllegalStateException(error); });
                    modifiers++;
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            }
            check(abilities == 15 && modifiers == 9, "Missing ability or loot modifier");
            com.mojang.logging.LogUtils.getLogger().info("Backport checks passed: {} relics, {} abilities, {} stats, {} loot modifiers",
                    ReliquifiedGoety.ITEMS.getEntries().size(), abilities, stats, modifiers);
        });
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new IllegalStateException(message);
    }
}
