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
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.Keyframe;
import org.joml.Vector3f;

final class ScalkMaskModel extends HierarchicalModel<LivingEntity> {
    private final Map<String, AnimationDefinition> animations = new LinkedHashMap<>();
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

    private static AnimationDefinition animation(ResourceManager resources, String name) throws IOException {
        var path = ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "animations/entity/scalk_mask/" + name + ".json");
        try (var reader = resources.getResourceOrThrow(path).openAsReader()) {
            var data = JsonParser.parseReader(reader).getAsJsonObject();
            var builder = AnimationDefinition.Builder.withLength(data.get("length").getAsFloat());
            if (data.has("loop") && data.get("loop").getAsBoolean()) builder.looping();
            for (var entry : data.getAsJsonArray("animations")) {
                var channel = entry.getAsJsonObject();
                var frames = new ArrayList<Keyframe>();
                for (var element : channel.getAsJsonArray("keyframes")) {
                    var frame = element.getAsJsonObject();
                    var v = vector(frame.getAsJsonArray("target"));
                    frames.add(new Keyframe(frame.get("timestamp").getAsFloat(),
                            KeyframeAnimations.degreeVec(v.x, v.y, v.z), AnimationChannel.Interpolations.CATMULLROM));
                }
                builder.addAnimation(channel.get("bone").getAsString(),
                        new AnimationChannel(AnimationChannel.Targets.ROTATION, frames.toArray(Keyframe[]::new)));
            }
            return builder.build();
        }
    }

    static void reload(ResourceManager resources) {
        var path = ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "models/entity/scalk_mask.json");
        try (var reader = resources.getResourceOrThrow(path).openAsReader()) {
            var model = new ScalkMaskModel(readBone(JsonParser.parseReader(reader).getAsJsonObject()));
            for (var name : List.of("idle", "run", "jump", "fall", "roar_cast")) {
                model.animations.put(name, animation(resources, name));
            }
            instance = model;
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
        var cast = ReliquifiedGoety.SCALK_MASK_CAST.peek(entity);
        if (cast != null) {
            double elapsed = Math.max(0, entity.level().getGameTime() + (double) partialTick - cast.startedAt());
            if (!cast.released() && cast.durationTicks() > 0) {
                animateClip("roar_cast", CHARGE_END * net.minecraft.util.Mth.clamp(elapsed / cast.durationTicks(), 0, 1));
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
        var animation = animations.get(clip);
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
                vertices.vertex(transform.pose(), vertex.x, vertex.y, vertex.z)
                        .color(255, 255, 255, 255).uv(vertex.u, vertex.v)
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                        .normal(transform.normal(), quad.normal.x, quad.normal.y, quad.normal.z).endVertex();
            }
        }
        for (var child : bone.children) {
            renderBone(child, pose, vertices, light, texture);
        }
        pose.popPose();
    }
}
