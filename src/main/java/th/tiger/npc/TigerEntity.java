package th.tiger.npc;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import java.util.Comparator;
import java.util.UUID;

public class TigerEntity extends PathAwareEntity {
    private boolean following = false;
    private UUID targetPlayer;
    private int chatCooldown = 0;

    protected TigerEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setCustomName(Text.literal("ไทเกอร์"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(4, new LookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && following && targetPlayer != null) {
            PlayerEntity player = ((ServerWorld)getWorld()).getPlayerByUuid(targetPlayer);
            if (player != null && distanceTo(player) > 2.5) getNavigation().startMovingTo(player, 1.05);
        }
        if (!getWorld().isClient && chatCooldown-- <= 0) {
            chatCooldown = 20 * 90 + random.nextInt(20 * 90);
            PlayerEntity nearby = getWorld().getClosestPlayer(this, 5.0);
            if (nearby != null && random.nextInt(3) == 0) {
                nearby.sendMessage(Text.literal("§eไทเกอร์: §f" + (random.nextBoolean() ? "ทำอะไรอยู่เหรอ?" : "อยู่ตรงนี้นะ มีอะไรเรียกได้เลย")), false);
            }
        }
    }

    public static TigerEntity findNearest(PlayerEntity player) {
        return player.getWorld().getEntitiesByClass(TigerEntity.class,
            new Box(player.getBlockPos()).expand(24), e -> true)
            .stream().min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
    }

    public void setFollowing(boolean value) { this.following = value; }
    public void setTargetPlayer(PlayerEntity player) { this.targetPlayer = player.getUuid(); }

    public void reply(PlayerEntity player, String message) {
        String m = message.toLowerCase();
        String answer;
        if (m.contains("สวัสดี") || m.contains("หวัดดี")) answer = "สวัสดี! วันนี้เป็นยังไงบ้าง?";
        else if (m.contains("หิว") || m.contains("กิน")) answer = "ถ้ามีอาหารก็แบ่งกันได้นะ";
        else if (m.contains("ตาม")) { following = true; targetPlayer = player.getUuid(); answer = "ได้เลย ฉันจะตามไป"; }
        else if (m.contains("หยุด") || m.contains("อยู่")) { following = false; answer = "โอเค ฉันจะอยู่ตรงนี้"; }
        else if (m.contains("กอด")) answer = "เข้ามาสิ"; 
        else if (m.contains("รัก")) answer = "ขอบคุณนะ ฉันดีใจที่ได้อยู่เป็นเพื่อน";
        else answer = "อืม... เล่าให้ฟังอีกหน่อยสิ";
        player.sendMessage(Text.literal("§eไทเกอร์: §f" + answer), false);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isEmpty() && (stack.isOf(Items.BREAD) || stack.isOf(Items.COOKED_BEEF) || stack.isOf(Items.COOKED_CHICKEN) || stack.isOf(Items.APPLE))) {
            if (!player.getAbilities().creativeMode) stack.decrement(1);
            if (getWorld() instanceof ServerWorld sw) heal(4.0f);
            if (!getWorld().isClient) player.sendMessage(Text.literal("§eไทเกอร์: §fขอบคุณสำหรับอาหารนะ!"), true);
            return ActionResult.SUCCESS;
        }
        if (!getWorld().isClient) player.sendMessage(Text.literal("§eไทเกอร์: §fมีอะไรเหรอ? ลองใช้ /tiger chat ตามด้วยข้อความดูสิ"), false);
        return ActionResult.SUCCESS;
    }
}
