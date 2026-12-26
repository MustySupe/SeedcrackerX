package kaptainwutax.seedcrackerX.search;

import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.render.Cuboid;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Client side highlighting of chosen blocks and mobs. Everything runs on the main thread.
 */
public class SearchHighlighter {

    private static final SearchHighlighter INSTANCE = new SearchHighlighter();

    private static final int[] PALETTE = {
            0xFFFF5555, 0xFF55FF55, 0xFF55FFFF, 0xFFFFFF55, 0xFFFF55FF, 0xFFFFAA00, 0xFF5599FF, 0xFFFFFFFF
    };
    private static final int MOB_COLOR = 0xFFFF3333;
    private static final int MAX_BLOCK_BOXES = 800;
    private static final int MAX_PER_CHUNK = 300;
    private static final double MOB_RANGE = 128.0;

    private String selectionKey = "";
    private Set<Block> targetBlocks = new HashSet<>();
    private Map<Block, Integer> blockColors = new HashMap<>();
    private Set<EntityType<?>> targetMobs = new HashSet<>();

    private ClientLevel lastLevel = null;
    private final Map<Long, List<Cuboid>> chunkResults = new HashMap<>();
    private int cursor = 0;

    public static SearchHighlighter get() {
        return INSTANCE;
    }

    public static void registerEvents() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> INSTANCE.tick(client));
    }

    public void clear() {
        this.chunkResults.clear();
        this.cursor = 0;
        this.selectionKey = "";
    }

    private void refreshTargets() {
        Config cfg = Config.get();
        String key = cfg.searchBlocks + "|" + cfg.searchMobs;
        if (key.equals(this.selectionKey)) return;
        this.selectionKey = key;
        this.chunkResults.clear();
        this.cursor = 0;

        Set<Block> blocks = new HashSet<>();
        Map<Block, Integer> colors = new HashMap<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            String id = String.valueOf(BuiltInRegistries.BLOCK.getKey(block));
            if (cfg.searchBlocks.contains(id.replace("minecraft:", ""))) {
                blocks.add(block);
                colors.put(block, PALETTE[Math.abs(id.hashCode()) % PALETTE.length]);
            }
        }
        this.targetBlocks = blocks;
        this.blockColors = colors;

        Set<EntityType<?>> mobs = new HashSet<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            String id = String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(type));
            if (cfg.searchMobs.contains(id.replace("minecraft:", ""))) {
                mobs.add(type);
            }
        }
        this.targetMobs = mobs;
    }

    private void tick(Minecraft mc) {
        Config cfg = Config.get();
        if (!cfg.searchEnabled || mc.level == null || mc.player == null) {
            if (!this.chunkResults.isEmpty()) this.chunkResults.clear();
            return;
        }

        refreshTargets();

        if (mc.level != this.lastLevel) {
            this.chunkResults.clear();
            this.lastLevel = mc.level;
        }

        if (this.targetBlocks.isEmpty()) {
            this.chunkResults.clear();
            return;
        }

        int radius = Math.max(1, Math.min(8, cfg.searchRadius));
        int pcx = ((int) Math.floor(mc.player.getX())) >> 4;
        int pcz = ((int) Math.floor(mc.player.getZ())) >> 4;

        int side = radius * 2 + 1;
        int total = side * side;
        for (int i = 0; i < 2; i++) {
            int n = this.cursor % total;
            this.cursor++;
            int cx = pcx - radius + n % side;
            int cz = pcz - radius + n / side;
            scanChunk(mc.level, cx, cz);
            if (this.cursor % total == 0) {
                dropFarChunks(pcx, pcz, radius + 1);
            }
        }
    }

    private void dropFarChunks(int pcx, int pcz, int maxDistance) {
        Iterator<Long> it = this.chunkResults.keySet().iterator();
        while (it.hasNext()) {
            long key = it.next();
            int cx = (int) (key >> 32);
            int cz = (int) key;
            if (Math.abs(cx - pcx) > maxDistance || Math.abs(cz - pcz) > maxDistance) {
                it.remove();
            }
        }
    }

    private void scanChunk(ClientLevel level, int cx, int cz) {
        long key = (((long) cx) << 32) | (cz & 0xFFFFFFFFL);
        LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
        if (chunk == null) {
            this.chunkResults.remove(key);
            return;
        }

        List<Cuboid> found = new ArrayList<>();
        LevelChunkSection[] sections = chunk.getSections();
        int minSection = chunk.getMinSectionY();

        for (int i = 0; i < sections.length && found.size() < MAX_PER_CHUNK; i++) {
            LevelChunkSection section = sections[i];
            if (section == null || section.hasOnlyAir()) continue;
            if (!section.maybeHas(state -> this.targetBlocks.contains(state.getBlock()))) continue;

            int baseY = (minSection + i) << 4;
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        Block block = state.getBlock();
                        if (!this.targetBlocks.contains(block)) continue;
                        BlockPos pos = new BlockPos((cx << 4) + x, baseY + y, (cz << 4) + z);
                        found.add(new Cuboid(pos, this.blockColors.getOrDefault(block, 0xFFFFFFFF)));
                        if (found.size() >= MAX_PER_CHUNK) break;
                    }
                }
            }
        }

        if (found.isEmpty()) {
            this.chunkResults.remove(key);
        } else {
            this.chunkResults.put(key, found);
        }
    }

    /**
     * Adds the boxes that should be drawn this frame (already moved relative to the camera).
     */
    public void collect(Set<Cuboid> out, Camera camera) {
        Config cfg = Config.get();
        Minecraft mc = Minecraft.getInstance();
        if (!cfg.searchEnabled || mc.level == null) return;

        refreshTargets();

        List<Cuboid> blockBoxes = new ArrayList<>();
        for (List<Cuboid> list : this.chunkResults.values()) {
            blockBoxes.addAll(list);
        }
        if (blockBoxes.size() > MAX_BLOCK_BOXES) {
            blockBoxes.sort(Comparator.comparingDouble(c -> camera.position().distanceToSqr(
                    c.getCenterPos().getX() + 0.5, c.getCenterPos().getY() + 0.5, c.getCenterPos().getZ() + 0.5)));
            blockBoxes = blockBoxes.subList(0, MAX_BLOCK_BOXES);
        }
        for (Cuboid cuboid : blockBoxes) {
            out.add(cuboid.offset(camera));
        }

        if (!this.targetMobs.isEmpty()) {
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity == mc.player) continue;
                if (!this.targetMobs.contains(entity.getType())) continue;
                if (entity.distanceToSqr(camera.position()) > MOB_RANGE * MOB_RANGE) continue;
                out.add(new Cuboid(entity.getBoundingBox(), MOB_COLOR).offset(camera));
            }
        }
    }
}
