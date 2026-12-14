package th.tiger.npc;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class TigerNpcMod implements ModInitializer {
    public static final String MOD_ID = "tigernpc";
    public static final EntityType<TigerEntity> TIGER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "tiger"),
            FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, TigerEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.8f))
                    .trackRangeBlocks(10)
                    .build()
    );

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(TIGER, TigerEntity.createAttributes());

        // ระบบฟังแชตปกติ: พิมพ์คุยในแชตได้เลยไม่ต้องพิมพ์ /tiger chat
        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            TigerEntity tiger = TigerEntity.findNearest(sender);
            if (tiger != null && tiger.distanceTo(sender) <= 16.0f) {
                tiger.reply(sender, message.getContent().getString());
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("tiger")
                    .then(literal("spawn").executes(ctx -> {
                        var player = ctx.getSource().getPlayerOrThrow();
                        var world = (ServerWorld) player.getWorld();
                        TigerEntity tiger = TIGER.create(world);
                        if (tiger == null) return 0;
                        BlockPos pos = player.getBlockPos().offset(player.getHorizontalFacing(), 2);
                        tiger.refreshPositionAndAngles(pos, player.getYaw(), 0);
                        world.spawnEntity(tiger);
                        ctx.getSource().sendFeedback(() -> Text.literal("§aไทเกอร์: มาแล้ว! ลองพิมพ์คุยในแชตหรือคลิกขวาลูบหัวได้เลย"), false);
                        return 1;
                    }))
                    .then(literal("follow").executes(ctx -> {
                        TigerEntity tiger = TigerEntity.findNearest(ctx.getSource().getPlayerOrThrow());
                        if (tiger == null) { ctx.getSource().sendError(Text.literal("ยังไม่พบไทเกอร์")); return 0; }
                        tiger.setFollowing(true);
                        tiger.setTargetPlayer(ctx.getSource().getPlayerOrThrow());
                        ctx.getSource().sendFeedback(() -> Text.literal("§eไทเกอร์จะเดินตามคุณ"), false);
                        return 1;
                    }))
                    .then(literal("stay").executes(ctx -> {
                        TigerEntity tiger = TigerEntity.findNearest(ctx.getSource().getPlayerOrThrow());
                        if (tiger == null) { ctx.getSource().sendError(Text.literal("ยังไม่พบไทเกอร์")); return 0; }
                        tiger.setFollowing(false);
                        ctx.getSource().sendFeedback(() -> Text.literal("§eไทเกอร์จะอยู่ตรงนี้"), false);
                        return 1;
                    }))
                    .then(literal("unfollow").executes(ctx -> {
                        TigerEntity tiger = TigerEntity.findNearest(ctx.getSource().getPlayerOrThrow());
                        if (tiger == null) { ctx.getSource().sendError(Text.literal("ยังไม่พบไทเกอร์")); return 0; }
                        tiger.setFollowing(false);
                        ctx.getSource().sendFeedback(() -> Text.literal("§eไทเกอร์หยุดเดินตามแล้ว"), false);
                        return 1;
                    }))
                    .then(literal("hug").executes(ctx -> {
                        var player = ctx.getSource().getPlayerOrThrow();
                        TigerEntity tiger = TigerEntity.findNearest(player);
                        if (tiger == null) { ctx.getSource().sendError(Text.literal("ยังไม่พบไทเกอร์")); return 0; }
                        tiger.triggerHug(player);
                        return 1;
                    }))
                    .then(literal("chat").then(argument("message", StringArgumentType.greedyString()).executes(ctx -> {
                        TigerEntity tiger = TigerEntity.findNearest(ctx.getSource().getPlayerOrThrow());
                        if (tiger == null) { ctx.getSource().sendError(Text.literal("ยังไม่พบไทเกอร์")); return 0; }
                        String msg = StringArgumentType.getString(ctx, "message");
                        tiger.reply(ctx.getSource().getPlayerOrThrow(), msg);
                        return 1;
                    })))
            );
        });
    }
}

