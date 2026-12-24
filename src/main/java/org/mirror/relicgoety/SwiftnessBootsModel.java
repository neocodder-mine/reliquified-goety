package org.mirror.relicgoety;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

final class SwiftnessBootsModel {
    private static final float TEXTURE_SIZE = 32;
    private static final float FOOT_WIDTH = 1.14F;

    // Blockbench face order. Each face uses its own UV rectangle in the texture.
    private static final Direction[] FACES = {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN
    };
    private static final int[][] CORNERS = {
            {5, 1, 0, 4}, {7, 3, 1, 5}, {6, 2, 3, 7},
            {4, 0, 2, 6}, {4, 6, 7, 5}, {2, 0, 1, 3}
    };
    private static final List<Quad> QUADS = bake();

    private SwiftnessBootsModel() {}

    static void render(PoseStack pose, VertexConsumer buffer, int light, boolean left) {
        pose.translate(0, 12 / 16F, 0);
        pose.scale(left ? -FOOT_WIDTH : FOOT_WIDTH, -1, FOOT_WIDTH);
        var transform = pose.last();
        for (var quad : QUADS) {
            var normal = quad.normal();
            for (int i = 0; i < quad.vertices().length; i++) {
                // The left boot mirrors X, so the two sides need opposite winding.
                var vertex = quad.vertices()[left ? i : 3 - i];
                var pos = vertex.position();
                buffer.vertex(transform.pose(), pos.x(), pos.y(), pos.z())
                        .color(255, 255, 255, 255).uv(vertex.u(), vertex.v())
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                        .normal(transform.normal(), normal.x(), normal.y(), normal.z()).endVertex();
            }
        }
    }

    private static List<Quad> bake() {
        var quads = new ArrayList<Quad>();
        addPiece(quads, 6, 0, 6, 10, 2, 11, 0, new int[][] {
                {12, 8, 16, 10}, {12, 6, 17, 8}, {12, 10, 16, 12},
                {8, 12, 13, 14}, {0, 0, 4, 5}, {4, 0, 8, 5}
        });
        addPiece(quads, 6, 2, 7, 10, 6, 11, 0, new int[][] {
                {0, 5, 4, 9}, {4, 5, 8, 9}, {8, 0, 12, 4},
                {8, 4, 12, 8}, {8, 8, 12, 12}, {0, 9, 4, 13}
        });
        addPiece(quads, 5.99F, 3.55469F, 9.97961F, 5.99F, 6.05469F, 13.97961F, -17, new int[][] {
                null, {4, 9, 8, 12}, null, {12, 0, 16, 3}, null, null
        });
        addPiece(quads, 10, 3.55469F, 9.97961F, 10, 6.05469F, 13.97961F, -17, new int[][] {
                null, {12, 3, 16, 6}, null, {4, 12, 8, 15}, null, null
        });
        return List.copyOf(quads);
    }

    private static void addPiece(List<Quad> quads, float x0, float y0, float z0,
                                 float x1, float y1, float z1, float pitch, int[][] faces) {
        var rotation = Axis.XP.rotationDegrees(pitch);
        for (int face = 0; face < faces.length; face++) {
            var uv = faces[face];
            if (uv == null) {
                continue;
            }
            var vertices = new Vertex[4];
            for (int corner = 0; corner < vertices.length; corner++) {
                int bits = CORNERS[face][corner];
                float x = ((bits & 1) == 0 ? x0 : x1) - 8;
                float y = (bits & 4) == 0 ? y0 : y1;
                float z = ((bits & 2) == 0 ? z0 : z1) - 9;
                float u = uv[corner < 2 ? 0 : 2] / TEXTURE_SIZE;
                float v = uv[corner == 0 || corner == 3 ? 1 : 3] / TEXTURE_SIZE;
                vertices[corner] = new Vertex(rotation.transform(new Vector3f(x / 16, y / 16, z / 16)), u, v);
            }
            quads.add(new Quad(rotation.transform(FACES[face].step()), vertices));
        }
    }

    private record Quad(Vector3f normal, Vertex[] vertices) {}

    private record Vertex(Vector3f position, float u, float v) {}
}
