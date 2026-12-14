package th.tiger.npc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;

public class TigerNpcClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(TigerNpcMod.TIGER, context ->
            new MobEntityRenderer<TigerEntity, PlayerEntityModel<TigerEntity>>(
                context,
                new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false),
                0.45f
            ) {
                @Override
                public Identifier getTexture(TigerEntity entity) {
                    return Identifier.of(TigerNpcMod.MOD_ID, "textures/entity/tiger.png");
                }
            }
        );
    }
}
