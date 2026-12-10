package cn.nightmare9948.disccrafting.entity;

import cn.nightmare9948.disccrafting.ClientBridge;
import cn.nightmare9948.disccrafting.ModItems;
import cn.nightmare9948.disccrafting.component.DiscData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * 放置在地上的随身听：一个不会动的实体，附近玩家会听到它正在放的曲子，
 * 同时飘出音符粒子。
 * 右键打开它自己的控制界面（播放 / 暂停 / 音量），左键敲一下收回物品。
 */
public class WalkmanEntity extends Entity {
    private static final EntityDataAccessor<String> TRACK_ID =
        SynchedEntityData.defineId(WalkmanEntity.class, EntityDataSerializers.STRING);
    /** 原版唱片曲目编号（比如 minecraft:cat），用原版唱片时才有值。 */
    private static final EntityDataAccessor<String> SONG_ID =
        SynchedEntityData.defineId(WalkmanEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> PLAYING =
        SynchedEntityData.defineId(WalkmanEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> VOLUME =
        SynchedEntityData.defineId(WalkmanEntity.class, EntityDataSerializers.FLOAT);
    /** 单曲循环开关，跟着这台随身听走。 */
    private static final EntityDataAccessor<Boolean> LOOP =
        SynchedEntityData.defineId(WalkmanEntity.class, EntityDataSerializers.BOOLEAN);

    public WalkmanEntity(EntityType<? extends Entity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TRACK_ID, "");
        builder.define(SONG_ID, "");
        builder.define(PLAYING, true);
        builder.define(VOLUME, 1.0f);
        builder.define(LOOP, false);
    }

    public String getTrackId() {
        return this.getEntityData().get(TRACK_ID);
    }

    public void setTrackId(String trackId) {
        this.getEntityData().set(TRACK_ID, trackId == null ? "" : trackId);
    }

    public String getSongId() {
        return this.getEntityData().get(SONG_ID);
    }

    public void setSongId(String songId) {
        this.getEntityData().set(SONG_ID, songId == null ? "" : songId);
    }

    public boolean isPlaying() {
        return this.getEntityData().get(PLAYING);
    }

    public void setPlaying(boolean playing) {
        this.getEntityData().set(PLAYING, playing);
    }

    /** 0~2 倍音量，只影响这一台随身听，不动全局设置。 */
    public float getVolume() {
        return this.getEntityData().get(VOLUME);
    }

    public void setVolume(float volume) {
        this.getEntityData().set(VOLUME, Math.max(0.0f, Math.min(2.0f, volume)));
    }

    /** 这一台随身听是不是单曲循环。 */
    public boolean isLooping() {
        return this.getEntityData().get(LOOP);
    }

    public void setLooping(boolean looping) {
        this.getEntityData().set(LOOP, looping);
    }

    // 音符粒子不在这里冒：改由客户端音频层在“确实在出声”时触发，
    // 这样暂停、静音、放完、离得太远都不会再飘音符。

    /** 右键：客户端打开这台随身听自己的控制界面。 */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 hitPos) {
        if (this.level().isClientSide()) {
            ClientBridge.openWalkmanScreen(this);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() != null) {
            ItemStack stack = new ItemStack(ModItems.WALKMAN);
            this.spawnAtLocation(level, stack);
            this.discard();
        }
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    /** 用来给渲染层和音频层判断当前曲目是否还在。 */
    public DiscData peekDiscData() {
        String id = this.getTrackId();
        return id.isEmpty() ? null : new DiscData(id, "", 1, 0);
    }

    /** 这台随身听正在放的是不是原版唱片。 */
    public boolean isVanillaRecord() {
        return !this.getSongId().isEmpty();
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.setTrackId(input.getStringOr("Track", ""));
        this.setSongId(input.getStringOr("Song", ""));
        this.setPlaying(input.getBooleanOr("Playing", true));
        this.setVolume(input.getFloatOr("Volume", 1.0f));
        this.setLooping(input.getBooleanOr("Loop", false));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putString("Track", this.getTrackId());
        output.putString("Song", this.getSongId());
        output.putBoolean("Playing", this.isPlaying());
        output.putFloat("Volume", this.getVolume());
        output.putBoolean("Loop", this.isLooping());
    }
}
