package org.mirror.relicgoety;

import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;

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
            PARTICLES.register("resonance_mark", () -> new ParticleType<ResonanceMarkOptions>(true) {
                @Override
                public com.mojang.serialization.MapCodec<ResonanceMarkOptions> codec() {
                    return ResonanceMarkOptions.CODEC;
                }

                @Override
                public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ResonanceMarkOptions> streamCodec() {
                    return ResonanceMarkOptions.STREAM_CODEC;
                }
            });
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
    static final Supplier<EntityType<ThrownCorruptedSeeds>> THROWN_SEEDS = ENTITIES.register("thrown_corrupted_seeds",
            () -> EntityType.Builder.<ThrownCorruptedSeeds>of(ThrownCorruptedSeeds::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4)
                    .build(MOD_ID + ":thrown_corrupted_seeds"));
    static final Supplier<EntityType<UnderwaterWhip>> WATER_WHIP = ENTITIES.register("underwater_whip",
            () -> EntityType.Builder.<UnderwaterWhip>of(UnderwaterWhip::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(20).noSave().noSummon()
                    .build(MOD_ID + ":underwater_whip"));
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD_ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MOD_ID);
    static final DeferredHolder<MobEffect, MobEffect> GHOST_FORM =
            EFFECTS.register("ghost_form", GhostForm::new);
    static final Supplier<AttachmentType<GhostForm.State>> GHOST_STATE =
            ATTACHMENTS.register("ghost_state", () -> AttachmentType.builder(GhostForm.State::new).build());
    static final Supplier<AttachmentType<SkyWalking>> SKY_WALKING =
            ATTACHMENTS.register("sky_walking", () -> AttachmentType.builder(SkyWalking::new).build());
    static final Supplier<AttachmentType<SwiftnessBoots.Evasion>> EVASION =
            ATTACHMENTS.register("evasion", () -> AttachmentType.builder(SwiftnessBoots.Evasion::new).build());
    static final Supplier<AttachmentType<Vec3>> BOOTS_LAST_POSITION =
            ATTACHMENTS.register("boots_last_position", () -> AttachmentType.builder(() -> Vec3.ZERO).build());
    static final Supplier<AttachmentType<Integer>> CLOAK_HITS =
            ATTACHMENTS.register("cloak_hits", () -> AttachmentType.builder(() -> 0).build());
    static final Supplier<AttachmentType<Long>> SATURATION_READY_AT = ATTACHMENTS.register("saturation_ready_at",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).copyOnDeath().build());
    static final Supplier<AttachmentType<Long>> SOUL_MENDING_READY_AT = ATTACHMENTS.register("soul_mending_ready_at",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).copyOnDeath().build());
    static final Supplier<AttachmentType<CompulsionPearl.Control>> COMPULSION =
            ATTACHMENTS.register("compulsion", () -> AttachmentType.builder(() -> CompulsionPearl.Control.EMPTY)
                    .serialize(CompulsionPearl.Control.CODEC).build());
    static final Supplier<AttachmentType<Long>> COMPULSION_READY_AT = ATTACHMENTS.register("compulsion_ready_at",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).copyOnDeath().build());
    static final Supplier<AttachmentType<ResonanceBeadsItem.State>> RESONANCE =
            ATTACHMENTS.register("resonance", () -> AttachmentType.builder(ResonanceBeadsItem.State::new).build());
    static final Supplier<AttachmentType<ResonanceBeadsItem.Cast>> RESONANCE_CAST =
            ATTACHMENTS.register("resonance_cast", () -> AttachmentType.<ResonanceBeadsItem.Cast>builder(() -> null).build());
    static final Supplier<AttachmentType<ScalkMask.State>> SCALK_MASK_STATE =
            ATTACHMENTS.register("scalk_mask_state", () -> AttachmentType.builder(ScalkMask.State::new).build());
    static final Supplier<AttachmentType<ScalkMaskCast>> SCALK_MASK_CAST =
            ATTACHMENTS.register("scalk_mask_cast", () -> AttachmentType.builder(() -> ScalkMaskCast.EMPTY)
                    .sync((holder, viewer) -> holder == viewer, ScalkMaskCast.STREAM_CODEC).build());
    static final Supplier<AttachmentType<ProtectiveBelt.State>> PROTECTIVE_BELT_STATE =
            ATTACHMENTS.register("protective_belt_state", () -> AttachmentType.builder(() -> ProtectiveBelt.State.EMPTY)
                    .serialize(ProtectiveBelt.State.CODEC).copyOnDeath().build());
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);
    static final Supplier<DataComponentType<AbsorptionRing.State>> ABSORPTION_CHARGE =
            COMPONENTS.registerComponentType("absorption_charge", builder -> builder.persistent(AbsorptionRing.State.CODEC));
    static final Supplier<DataComponentType<FlamingQuiver.ChargeState>> QUIVER_CHARGE =
            COMPONENTS.registerComponentType("quiver_charge", builder -> builder.persistent(FlamingQuiver.ChargeState.CODEC));
    static final Supplier<AttachmentType<ArrayDeque<FlamingQuiver.FollowUp>>> QUIVER_FOLLOW_UPS =
            ATTACHMENTS.register("quiver_follow_ups",
                    () -> AttachmentType.builder(() -> new ArrayDeque<FlamingQuiver.FollowUp>()).build());
    static final DeferredHolder<Item, ResearchRelicItem> BOOTS_OF_SWIFTNESS =
            ITEMS.register("boots_of_swiftness", BootsOfSwiftnessItem::new);
    static final DeferredHolder<Item, CorruptedSeeds> CORRUPTED_SEEDS =
            ITEMS.register("corrupted_seeds", CorruptedSeeds::new);
    static final DeferredHolder<Item, ResearchRelicItem> SOUL_HEALER =
            ITEMS.register("soul_healer", SoulHealerItem::new);
    static final DeferredHolder<Item, ResearchRelicItem> GHOSTE_CLOACK =
            ITEMS.register("ghoste_cloack", GhosteCloackItem::new);
    static final DeferredHolder<Item, AbsorptionRingItem> ABSORPTION_RING =
            ITEMS.register("absorption_ring", AbsorptionRingItem::new);
    static final DeferredHolder<Item, CompulsionPearlItem> COMPULSION_PEARL =
            ITEMS.register("compulsion_pearl", CompulsionPearlItem::new);
    static final DeferredHolder<Item, ResearchRelicItem> FLAMING_QUIVER =
            ITEMS.register("flaming_quiver", FlamingQuiverItem::new);

    static final DeferredHolder<Item, ResonanceBeadsItem> RESONANCE_BEADS =
            ITEMS.register("resonance_beads", ResonanceBeadsItem::new);

    static final DeferredHolder<Item, ScalkMaskItem> SCALK_MASK =
            ITEMS.register("scalk_mask", ScalkMaskItem::new);

    static final DeferredHolder<Item, UnderwaterWhipItem> UNDERWATER_WHIP =
            ITEMS.register("underwater_whip", UnderwaterWhipItem::new);

    static final DeferredHolder<Item, ProtectiveBeltItem> PROTECTIVE_BELT =
            ITEMS.register("protective_belt", ProtectiveBeltItem::new);

    public ReliquifiedGoety(IEventBus modBus) {
        modBus.addListener(SkyStep::register);
        modBus.addListener(ScalkMaskInput::register);
        modBus.addListener(UnderwaterWhip::registerAttributes);
        ITEMS.register(modBus);
        PARTICLES.register(modBus);
        ENTITIES.register(modBus);
        ATTACHMENTS.register(modBus);
        COMPONENTS.register(modBus);
        EFFECTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(GhostForm::onDamage);
        NeoForge.EVENT_BUS.addListener(GhostForm::onTargetChange);
        NeoForge.EVENT_BUS.addListener(GhostForm::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(GhostForm::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(GhostForm::onLogin);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, SwiftnessBoots::dodge);
        NeoForge.EVENT_BUS.addListener(SwiftnessBoots::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ThrownCorruptedSeeds::onDeath);
        NeoForge.EVENT_BUS.addListener(CorruptedSeeds::preventCuriosEquip);
        NeoForge.EVENT_BUS.addListener(SoulHealer::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(GhosteCloack::onDamage);
        NeoForge.EVENT_BUS.addListener(GhosteCloack::onCurioChange);
        NeoForge.EVENT_BUS.addListener(FlamingQuiver::fireFollowUps);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AbsorptionRing::shockwave);
        NeoForge.EVENT_BUS.addListener(CompulsionPearl::onLogin);
        NeoForge.EVENT_BUS.addListener(CompulsionPearl::onRespawn);
        NeoForge.EVENT_BUS.addListener(CompulsionPearl::onJoin);
        NeoForge.EVENT_BUS.addListener(CompulsionPearl::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, CompulsionPearl::onTarget);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, CompulsionPearl::onDamage);
        NeoForge.EVENT_BUS.addListener(ResonanceBeadsItem::onModeSwitch);
        NeoForge.EVENT_BUS.addListener(ResonanceBeadsItem::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(ResonanceBeadsItem::onSpellDamage);
        NeoForge.EVENT_BUS.addListener(ResonanceBeadsItem::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ResonanceBeadsItem::onUseStart);
        NeoForge.EVENT_BUS.addListener(ResonanceBeadsItem::onTick);
        NeoForge.EVENT_BUS.addListener(ScalkMask::onTick);
        NeoForge.EVENT_BUS.addListener(ProtectiveBelt::onPlayerTick);
    }
}
