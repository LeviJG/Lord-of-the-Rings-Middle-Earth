package net.blueskiez77.lord_of_the_rings__middle_earth.client.render;

import java.util.List;
import java.util.function.Predicate;
import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRBuildingBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRDecorationBlocks;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * LOTRBlockRock.getIcon: Mordor rock with Withered Moss on top shows the moss down its sides
 * (rock_mordor_moss, the texture "Mossy Mordor Rock" is made of). Mordor rock's own model,
 * with its four sides baked again in the mossy sprite when it is.
 */
public final class LOTRMossyMordorRockModel implements BlockStateModel {

    private static final Identifier MOSSY_SIDE = Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "block/mordor_moss_rock");

    private final BlockStateModel rock;
    private final Material.Baked mossySide;

    private LOTRMossyMordorRockModel(BlockStateModel rock, Material.Baked mossySide) {
        this.rock = rock;
        this.mossySide = mossySide;
    }

    public static void init() {
        ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register((model, bake) ->
                bake.state().is(LOTRBuildingBlocks.MORDOR_ROCK)
                        ? new LOTRMossyMordorRockModel(model, bake.baker().materials().get(new Material(MOSSY_SIDE),
                                () -> "lotr mossy Mordor rock"))
                        : model));
    }

    private static boolean isMossCapped(BlockAndTintGetter level, BlockPos pos) {
        return level.getBlockState(pos.above()).is(LOTRDecorationBlocks.MORDOR_MOSS);
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
                          RandomSource random, Predicate<@Nullable Direction> cullTest) {
        if (!isMossCapped(level, pos)) {
            this.rock.emitQuads(emitter, level, pos, state, random, cullTest);
            return;
        }
        emitter.pushTransform(quad -> {
            if (quad.nominalFace() != null && quad.nominalFace().getAxis().isHorizontal()) {
                quad.materialBake(this.mossySide, MutableQuadView.BAKE_LOCK_UV);
            }
            return true;
        });
        this.rock.emitQuads(emitter, level, pos, state, random, cullTest);
        emitter.popTransform();
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        record Key(Object rock, boolean mossy) {
        }
        return new Key(this.rock.createGeometryKey(level, pos, state, random), isMossCapped(level, pos));
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        this.rock.collectParts(random, parts);
    }

    @Override
    public Material.Baked particleMaterial() {
        return this.rock.particleMaterial();
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags() {
        return this.rock.materialFlags();
    }
}
