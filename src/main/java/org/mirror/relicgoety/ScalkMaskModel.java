package org.mirror.relicgoety;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.entity.animation.json.AnimationHolder;
import org.joml.Vector3f;

final class ScalkMaskModel extends HierarchicalModel<LivingEntity> {
    private static final Map<String, AnimationHolder> ANIMATIONS = Map.of(
            "idle", animation("idle"), "run", animation("run"), "jump", animation("jump"),
            "fall", animation("fall"), "roar_cast", animation("roar_cast"));
    private static final float CHARGE_END = 6;
    static ScalkMaskModel instance;

    private final Bone body;
    private final ModelPart root;
    private final Vector3f animationVector = new Vector3f();
    private final Map<LivingEntity, Motion> motions = new WeakHashMap<>();

    private record Vertex(float x, float y, float z, float u, float v) {}
    private record Quad(int texture, Vector3f normal, List<Vertex> vertices) {}
    private record Bone(String name, ModelPart part, List<Quad> quads, List<Bone> children) {}
    private record Motion(String clip, float startedAt) {}

    private ScalkMaskModel(Bone body) {
        this.body = body;
        this.root = new ModelPart(List.of(), Map.of(body.name, body.part));
    }

    private static AnimationHolder animation(String name) {
        return getAnimation(ResourceLocation.fromNamespaceAndPath(
                ReliquifiedGoety.MOD_ID, "scalk_mask/" + name));
    }

    static void reload(ResourceManager resources) {
        var path = ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "models/entity/scalk_mask.json");
        try (var reader = resources.getResourceOrThrow(path).openAsReader()) {
            instance = new ScalkMaskModel(readBone(JsonParser.parseReader(reader).getAsJsonObject()));
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Could not load Scalk Mask model", exception);
        }
    }

    private static Bone readBone(JsonObject data) {
        var children = new ArrayList<Bone>();
        var parts = new LinkedHashMap<String, ModelPart>();
        for (var entry : data.getAsJsonArray("children")) {
            var child = readBone(entry.getAsJsonObject());
            children.add(child);
            parts.put(child.name, child.part);
        }
        var part = new ModelPart(List.of(), parts);
        var pivot = vector(data.getAsJsonArray("pivot"));
        var rotation = vector(data.getAsJsonArray("rotation")).mul(Mth.DEG_TO_RAD);
        part.setInitialPose(PartPose.offsetAndRotation(pivot.x, pivot.y, pivot.z,
                rotation.x, rotation.y, rotation.z));
        part.resetPose();

        var quads = new ArrayList<Quad>();
        for (var entry : data.getAsJsonArray("quads")) {
            var quad = entry.getAsJsonObject();
            var vertices = new ArrayList<Vertex>();
            for (var vertex : quad.getAsJsonArray("vertices")) {
                var point = vertex.getAsJsonArray();
                vertices.add(new Vertex(point.get(0).getAsFloat(), point.get(1).getAsFloat(),
                        point.get(2).getAsFloat(), point.get(3).getAsFloat(), point.get(4).getAsFloat()));
            }
            quads.add(new Quad(quad.get("texture").getAsInt(), vector(quad.getAsJsonArray("normal")),
                    List.copyOf(vertices)));
        }
        return new Bone(data.get("name").getAsString(), part, List.copyOf(quads), List.copyOf(children));
    }

    private static Vector3f vector(JsonArray values) {
        return new Vector3f(values.get(0).getAsFloat(), values.get(1).getAsFloat(), values.get(2).getAsFloat());
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float partialTick = age - entity.tickCount;
        var cast = entity.getExistingDataOrNull(ReliquifiedGoety.SCALK_MASK_CAST);
        if (cast != null) {
            double elapsed = Math.max(0, entity.level().getGameTime() + (double) partialTick - cast.startedAt());
            if (!cast.released() && cast.durationTicks() > 0) {
                animateClip("roar_cast", CHARGE_END * Math.clamp(elapsed / cast.durationTicks(), 0, 1));
                return;
            }
            if (cast.released() && elapsed < ScalkMaskCast.RELEASE_TICKS) {
                animateClip("roar_cast", CHARGE_END + elapsed / 20);
                return;
            }
        }

        String clip;
        if (!entity.onGround() && !entity.isInWater()) {
            boolean rising = entity.getY() - entity.yo > 0.001 || entity.getDeltaMovement().y > 0.001;
            clip = rising ? "jump" : "fall";
        } else {
            clip = limbSwingAmount > 0.01F ? "run" : "idle";
        }
        var motion = motions.get(entity);
        if (motion == null || !clip.equals(motion.clip)) {
            motion = new Motion(clip, age);
            motions.put(entity, motion);
        }
        animateClip(clip, Math.max(0, age - motion.startedAt) / 20);
    }

    private void animateClip(String clip, double seconds) {
        var animation = ANIMATIONS.get(clip).getOrNull();
        if (animation != null) {
            KeyframeAnimations.animate(this, animation, (long) (seconds * 1000), 1, animationVector);
        }
    }

    void renderLayer(PoseStack pose, VertexConsumer vertices, int light, int texture) {
        renderBone(body, pose, vertices, light, texture);
    }

    private static void renderBone(Bone bone, PoseStack pose, VertexConsumer vertices, int light, int texture) {
        pose.pushPose();
        bone.part.translateAndRotate(pose);
        var transform = pose.last();
        for (var quad : bone.quads) {
            if (quad.texture != texture) {
                continue;
            }
            for (int i = 0; i < quad.vertices.size(); i++) {
                var vertex = quad.vertices.get(i);
                vertices.addVertex(transform, vertex.x, vertex.y, vertex.z)
                        .setColor(-1).setUv(vertex.u, vertex.v)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                        .setNormal(transform, quad.normal.x, quad.normal.y, quad.normal.z);
            }
        }
        for (var child : bone.children) {
            renderBone(child, pose, vertices, light, texture);
        }
        pose.popPose();
    }
}
