package cn.nightmare9948.disccrafting.client.render;

import cn.nightmare9948.disccrafting.ModItems;
import cn.nightmare9948.disccrafting.entity.WalkmanEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 地上的随身听：按“掉落物”的摆法平放在地面上，播放时轻轻浮一点。 */
public class WalkmanEntityRenderer extends EntityRenderer<WalkmanEntity, WalkmanEntityRenderer.WalkmanRenderState> {

    public WalkmanEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.25f;
        this.shadowStrength = 0.35f;
    }

    @Override
    public WalkmanRenderState createRenderState() {
        return new WalkmanRenderState();
    }

    @Override
    public void extractRenderState(WalkmanEntity entity, WalkmanRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.playing = entity.isPlaying();
        state.yRot = entity.getYRot(partialTick);
        ItemStack stack = new ItemStack(ModItems.WALKMAN);
        // GROUND 摆法 = 原版掉落物那样平放在地上，不会悬在半空
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(
            state.item, stack, ItemDisplayContext.GROUND, entity.level(), entity, entity.getId());
    }

    @Override
    public void submit(WalkmanRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        poseStack.pushPose();
        float bob = state.playing
            ? (Mth.sin(state.ageInTicks * 0.1f) + 1.0f) * 0.012f
            : 0.0f;
        poseStack.translate(0.0, 0.02 + bob, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - state.yRot));
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    /** 渲染状态：这一台是不是在放、朝向，以及预先算好的物品模型。 */
    public static class WalkmanRenderState extends EntityRenderState {
        public boolean playing;
        public float yRot;
        public final ItemStackRenderState item = new ItemStackRenderState();
    }
}
