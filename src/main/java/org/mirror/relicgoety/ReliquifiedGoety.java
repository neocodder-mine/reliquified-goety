package org.mirror.relicgoety;

import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.eventbus.api.EventPriority;

import java.util.function.Supplier;
import java.util.ArrayDeque;

@Mod(ReliquifiedGoety.MOD_ID)
public final class ReliquifiedGoety {
    public static final String MOD_ID = "relicgoety";

    static final GameRules.Key<GameRules.BooleanValue> ABSORPTION_RING_PVP = GameRules.register(
            "relicgoetyRingPvp", GameRules.Category.PLAYER, GameRules.BooleanValue.create(false));

    private static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, MOD_ID);
    static final Supplier<ParticleType<ResonanceMarkOptions>> RESONANCE_MARK =
            PARTICLES.register("resonance_mark", () -> new ParticleType<ResonanceMarkOptions>(true, ResonanceMarkOptions.DESERIALIZER) {
                @Override
                public Codec<ResonanceMarkOptions> codec() {
                    return ResonanceMarkOptions.CODEC;
                }
            });
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
    static final Supplier<EntityType<ThrownCorruptedSeeds>> THROWN_SEEDS = ENTITIES.register("thrown_corrupted_seeds",
            () -> EntityType.Builder.<ThrownCorruptedSeeds>of(ThrownCorruptedSeeds::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4)
                    .build(MOD_ID + ":thrown_corrupted_seeds"));
    static final Supplier<EntityType<UnderwaterWhip>> WATER_WHIP = ENTITIES.register("underwater_whip",
            () -> EntityType.Builder.<UnderwaterWhip>of(UnderwaterWhip::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(20).noSave().noSummon()
                    .build(MOD_ID + ":underwater_whip"));
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MOD_ID);
    static final RegistryObject<MobEffect> GHOST_FORM =
            EFFECTS.register("ghost_form", GhostForm::new);
    static final EntityState<GhostForm.State> GHOST_STATE = new EntityState<>(GhostForm.State::new);
    static final EntityState<SkyWalking> SKY_WALKING = new EntityState<>(SkyWalking::new);
    static final EntityState<Vec3> BOOTS_LAST_POSITION = new EntityState<>(() -> Vec3.ZERO);
    static final EntityState<Integer> CLOAK_HITS = new EntityState<>(() -> 0);
    static final EntityState<Long> SOUL_MENDING_READY_AT = new EntityState<>("soul_mending_ready_at", Codec.LONG, () -> 0L);
    static final EntityState<CompulsionPearl.Control> COMPULSION = new EntityState<>("compulsion", CompulsionPearl.Control.CODEC, () -> CompulsionPearl.Control.EMPTY);
    static final EntityState<Long> COMPULSION_READY_AT = new EntityState<>("compulsion_ready_at", Codec.LONG, () -> 0L);
    static final EntityState<ResonanceBeadsItem.State> RESONANCE = new EntityState<>(ResonanceBeadsItem.State::new);
    static final EntityState<ResonanceBeadsItem.Cast> RESONANCE_CAST = new EntityState<>(() -> null);
    static final EntityState<ScalkMask.State> SCALK_MASK_STATE = new EntityState<>(ScalkMask.State::new);
    static final EntityState<ScalkMaskCast> SCALK_MASK_CAST = new EntityState<>(() -> ScalkMaskCast.EMPTY);
    static final EntityState<ProtectiveBelt.State> PROTECTIVE_BELT_STATE = new EntityState<>("protective_belt_state", ProtectiveBelt.State.CODEC, () -> ProtectiveBelt.State.EMPTY);
    static final EntityState<ArrayDeque<FlamingQuiver.FollowUp>> QUIVER_FOLLOW_UPS = new EntityState<>(ArrayDeque::new);
    static final ItemState<AbsorptionRing.State> ABSORPTION_CHARGE = new ItemState<>("absorption_charge", AbsorptionRing.State.CODEC, AbsorptionRing.State.EMPTY);
    static final ItemState<FlamingQuiver.ChargeState> QUIVER_CHARGE = new ItemState<>("quiver_charge", FlamingQuiver.ChargeState.CODEC, FlamingQuiver.ChargeState.EMPTY);

    static final RegistryObject<ResearchRelicItem> BOOTS_OF_SWIFTNESS =
            ITEMS.register("boots_of_swiftness", BootsOfSwiftnessItem::new);
    static final RegistryObject<CorruptedSeeds> CORRUPTED_SEEDS =
            ITEMS.register("corrupted_seeds", CorruptedSeeds::new);
    static final RegistryObject<ResearchRelicItem> SOUL_HEALER =
            ITEMS.register("soul_healer", SoulHealerItem::new);
    static final RegistryObject<ResearchRelicItem> GHOSTE_CLOACK =
            ITEMS.register("ghoste_cloack", GhosteCloackItem::new);
    static final RegistryObject<AbsorptionRingItem> ABSORPTION_RING =
            ITEMS.register("absorption_ring", AbsorptionRingItem::new);
    static final RegistryObject<CompulsionPearlItem> COMPULSION_PEARL =
            ITEMS.register("compulsion_pearl", CompulsionPearlItem::new);
    static final RegistryObject<ResearchRelicItem> FLAMING_QUIVER =
            ITEMS.register("flaming_quiver", FlamingQuiverItem::new);

    static final RegistryObject<ResonanceBeadsItem> RESONANCE_BEADS =
            ITEMS.register("resonance_beads", ResonanceBeadsItem::new);

    static final RegistryObject<ScalkMaskItem> SCALK_MASK =
            ITEMS.register("scalk_mask", ScalkMaskItem::new);

    static final RegistryObject<UnderwaterWhipItem> UNDERWATER_WHIP =
            ITEMS.register("underwater_whip", UnderwaterWhipItem::new);

    static final RegistryObject<ProtectiveBeltItem> PROTECTIVE_BELT =
            ITEMS.register("protective_belt", ProtectiveBeltItem::new);

    public ReliquifiedGoety() {
        var modBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        var modifiers = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_ID);
        modifiers.register("add_table", () -> RelicLootModifier.CODEC);
        modifiers.register(modBus);
        ScalkMaskInput.register();
        modBus.addListener(UnderwaterWhip::registerAttributes);
        ITEMS.register(modBus);
        PARTICLES.register(modBus);
        ENTITIES.register(modBus);
        EFFECTS.register(modBus);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, GhostForm::onDamage);
        MinecraftForge.EVENT_BUS.addListener(GhostForm::onTargetChange);
        MinecraftForge.EVENT_BUS.addListener(GhostForm::onIncomingDamage);
        MinecraftForge.EVENT_BUS.addListener(GhostForm::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(GhostForm::onLogin);
        MinecraftForge.EVENT_BUS.addListener(SwiftnessBoots::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(CorruptedSeeds::preventCuriosEquip);
        MinecraftForge.EVENT_BUS.addListener(SoulHealer::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(GhosteCloack::onDamage);
        MinecraftForge.EVENT_BUS.addListener(GhosteCloack::onCurioChange);
        MinecraftForge.EVENT_BUS.addListener(FlamingQuiver::fireFollowUps);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, AbsorptionRing::shockwave);
        MinecraftForge.EVENT_BUS.addListener(CompulsionPearl::onLogin);
        MinecraftForge.EVENT_BUS.addListener(CompulsionPearl::onRespawn);
        MinecraftForge.EVENT_BUS.addListener(CompulsionPearl::onJoin);
        MinecraftForge.EVENT_BUS.addListener(CompulsionPearl::onTick);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CompulsionPearl::onTarget);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CompulsionPearl::onDamage);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerEvent.Clone event) -> EntityState.copyOnDeath(event));
        MinecraftForge.EVENT_BUS.addListener(ResonanceBeadsItem::onEntityJoin);
        MinecraftForge.EVENT_BUS.addListener(ResonanceBeadsItem::onSpellDamage);
        MinecraftForge.EVENT_BUS.addListener(ResonanceBeadsItem::onIncomingDamage);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ResonanceBeadsItem::onUseStart);
        MinecraftForge.EVENT_BUS.addListener(ResonanceBeadsItem::onTick);
        MinecraftForge.EVENT_BUS.addListener(ScalkMask::onTick);
        MinecraftForge.EVENT_BUS.addListener(ProtectiveBelt::onPlayerTick);
    }
}
