package com.lieval.xrayspyglass.client.render;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class XRayBlockScanner {
    public record TargetInfo(String label, int strokeColor, int textColor) {}
    public record ScannedBlock(BlockPos pos, TargetInfo info, AABB aabb) {}

    private static final Map<Block, TargetInfo> TARGET_BLOCKS = new HashMap<>();
    private static volatile List<ScannedBlock> foundBlocks = Collections.emptyList();
    private static BlockPos lastScanPos = null;
    private static long lastScanTime = 0;
    private static boolean wasScoping = false;

    private static final ExecutorService SCAN_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "XRay-Scanner-Thread");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicBoolean IS_SCANNING = new AtomicBoolean(false);

    static {
        // Diamond
        TargetInfo diamond = new TargetInfo("💎 Diamond Ore", 0xFF00E5FF, 0xFF00E5FF);
        TargetInfo deepslateDiamond = new TargetInfo("💎 Deepslate Diamond Ore", 0xFF00E5FF, 0xFF00E5FF);
        register(Blocks.DIAMOND_ORE, diamond);
        register(Blocks.DEEPSLATE_DIAMOND_ORE, deepslateDiamond);
        register(Blocks.DIAMOND_BLOCK, new TargetInfo("💎 Diamond Block", 0xFF00E5FF, 0xFF00E5FF));

        // Ancient Debris & Netherite
        TargetInfo netherite = new TargetInfo("🟫 Ancient Debris", 0xFFFF3D00, 0xFFFF5722);
        register(Blocks.ANCIENT_DEBRIS, netherite);
        register(Blocks.NETHERITE_BLOCK, new TargetInfo("⬛ Netherite Block", 0xFFFF3D00, 0xFFFF5722));

        // Emerald
        TargetInfo emerald = new TargetInfo("🟩 Emerald Ore", 0xFF00E676, 0xFF00E676);
        TargetInfo deepslateEmerald = new TargetInfo("🟩 Deepslate Emerald Ore", 0xFF00E676, 0xFF00E676);
        register(Blocks.EMERALD_ORE, emerald);
        register(Blocks.DEEPSLATE_EMERALD_ORE, deepslateEmerald);
        register(Blocks.EMERALD_BLOCK, new TargetInfo("🟩 Emerald Block", 0xFF00E676, 0xFF00E676));

        // Gold
        TargetInfo gold = new TargetInfo("🪙 Gold Ore", 0xFFFFD700, 0xFFFFD700);
        TargetInfo deepslateGold = new TargetInfo("🪙 Deepslate Gold Ore", 0xFFFFD700, 0xFFFFD700);
        register(Blocks.GOLD_ORE, gold);
        register(Blocks.DEEPSLATE_GOLD_ORE, deepslateGold);
        register(Blocks.NETHER_GOLD_ORE, new TargetInfo("🪙 Nether Gold Ore", 0xFFFFD700, 0xFFFFD700));
        register(Blocks.RAW_GOLD_BLOCK, new TargetInfo("🪙 Raw Gold Block", 0xFFFFD700, 0xFFFFD700));
        register(Blocks.GOLD_BLOCK, new TargetInfo("🪙 Gold Block", 0xFFFFD700, 0xFFFFD700));

        // Iron
        TargetInfo iron = new TargetInfo("⚙️ Iron Ore", 0xFFE0E0E0, 0xFFE0E0E0);
        TargetInfo deepslateIron = new TargetInfo("⚙️ Deepslate Iron Ore", 0xFFE0E0E0, 0xFFE0E0E0);
        register(Blocks.IRON_ORE, iron);
        register(Blocks.DEEPSLATE_IRON_ORE, deepslateIron);
        register(Blocks.RAW_IRON_BLOCK, new TargetInfo("⚙️ Raw Iron Block", 0xFFE0E0E0, 0xFFE0E0E0));
        register(Blocks.IRON_BLOCK, new TargetInfo("⚙️ Iron Block", 0xFFE0E0E0, 0xFFE0E0E0));

        // Redstone
        TargetInfo redstone = new TargetInfo("🔴 Redstone Ore", 0xFFFF1744, 0xFFFF1744);
        TargetInfo deepslateRedstone = new TargetInfo("🔴 Deepslate Redstone Ore", 0xFFFF1744, 0xFFFF1744);
        register(Blocks.REDSTONE_ORE, redstone);
        register(Blocks.DEEPSLATE_REDSTONE_ORE, deepslateRedstone);
        register(Blocks.REDSTONE_BLOCK, new TargetInfo("🔴 Redstone Block", 0xFFFF1744, 0xFFFF1744));

        // Lapis
        TargetInfo lapis = new TargetInfo("🔵 Lapis Ore", 0xFF2979FF, 0xFF2979FF);
        TargetInfo deepslateLapis = new TargetInfo("🔵 Deepslate Lapis Ore", 0xFF2979FF, 0xFF2979FF);
        register(Blocks.LAPIS_ORE, lapis);
        register(Blocks.DEEPSLATE_LAPIS_ORE, deepslateLapis);
        register(Blocks.LAPIS_BLOCK, new TargetInfo("🔵 Lapis Block", 0xFF2979FF, 0xFF2979FF));

        // Copper
        TargetInfo copper = new TargetInfo("⚡ Copper Ore", 0xFFFF6D00, 0xFFFF6D00);
        TargetInfo deepslateCopper = new TargetInfo("⚡ Deepslate Copper Ore", 0xFFFF6D00, 0xFFFF6D00);
        register(Blocks.COPPER_ORE, copper);
        register(Blocks.DEEPSLATE_COPPER_ORE, deepslateCopper);
        register(Blocks.RAW_COPPER_BLOCK, new TargetInfo("⚡ Raw Copper Block", 0xFFFF6D00, 0xFFFF6D00));

        // Coal
        TargetInfo coal = new TargetInfo("⬛ Coal Ore", 0xFF9E9E9E, 0xFFBDBDBD);
        TargetInfo deepslateCoal = new TargetInfo("⬛ Deepslate Coal Ore", 0xFF9E9E9E, 0xFFBDBDBD);
        register(Blocks.COAL_ORE, coal);
        register(Blocks.DEEPSLATE_COAL_ORE, deepslateCoal);

        // Nether Quartz
        TargetInfo quartz = new TargetInfo("⚪ Quartz Ore", 0xFFECEFF1, 0xFFECEFF1);
        register(Blocks.NETHER_QUARTZ_ORE, quartz);

        // Amethyst
        TargetInfo amethyst = new TargetInfo("🔮 Amethyst Cluster", 0xFFE040FB, 0xFFE040FB);
        register(Blocks.AMETHYST_CLUSTER, amethyst);
        register(Blocks.BUDDING_AMETHYST, new TargetInfo("🔮 Budding Amethyst", 0xFFE040FB, 0xFFE040FB));

        // Chests & Containers
        TargetInfo chest = new TargetInfo("📦 Chest", 0xFFFFAB00, 0xFFFFAB00);
        register(Blocks.CHEST, chest);
        register(Blocks.TRAPPED_CHEST, new TargetInfo("📦 Trapped Chest", 0xFFFFAB00, 0xFFFFAB00));
        register(Blocks.BARREL, new TargetInfo("🛢️ Barrel", 0xFFFFAB00, 0xFFFFAB00));
        register(Blocks.ENDER_CHEST, new TargetInfo("👁️ Ender Chest", 0xFF00BFA5, 0xFF00BFA5));
        register(Blocks.SHULKER_BOX, new TargetInfo("🎒 Shulker Box", 0xFFBA68C8, 0xFFBA68C8));
        Blocks.DYED_SHULKER_BOX.forEach(b -> register(b, new TargetInfo("🎒 Shulker Box", 0xFFBA68C8, 0xFFBA68C8)));

        // Spawners & Vaults
        TargetInfo spawner = new TargetInfo("🔥 Spawner", 0xFFFF3D00, 0xFFFF3D00);
        register(Blocks.SPAWNER, spawner);
        register(Blocks.TRIAL_SPAWNER, new TargetInfo("⚔️ Trial Spawner", 0xFFFF3D00, 0xFFFF3D00));
        register(Blocks.VAULT, new TargetInfo("🗝️ Vault", 0xFFFFD700, 0xFFFFD700));
        register(Blocks.HEAVY_CORE, new TargetInfo("🗿 Heavy Core", 0xFF9E9E9E, 0xFF9E9E9E));
    }

    private static void register(Block block, TargetInfo info) {
        TARGET_BLOCKS.put(block, info);
    }

    public static boolean isTargetBlock(Block block) {
        if (block == null) return false;
        XRaySpyglassConfig config = XRaySpyglassConfig.getInstance();
        if (isContainerBlock(block)) {
            return config.showChests;
        }
        if (isSpawnerBlock(block)) {
            return true; // Spawners are always ON
        }
        if (TARGET_BLOCKS.containsKey(block)) {
            return config.showOres;
        }
        return false;
    }

    public static boolean isTargetBlock(Block block, BlockPos pos) {
        return isTargetBlock(block) || (!isContainerBlock(block) && !TARGET_BLOCKS.containsKey(block)
                && XRayStructureRenderer.contains(pos));
    }

    private static boolean isContainerBlock(Block block) {
        return block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || block == Blocks.BARREL
                || block == Blocks.ENDER_CHEST || block == Blocks.SHULKER_BOX
                || Blocks.DYED_SHULKER_BOX.asList().contains(block);
    }

    private static boolean isSpawnerBlock(Block block) {
        return block == Blocks.SPAWNER || block == Blocks.TRIAL_SPAWNER || block == Blocks.VAULT || block == Blocks.HEAVY_CORE;
    }

    public static void render(Frustum frustum) {
        if (!XRaySpyglassClientMod.isXRayActive()) {
            if (wasScoping) {
                foundBlocks = Collections.emptyList();
                wasScoping = false;
            }
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        wasScoping = true;
        BlockPos playerPos = mc.player.blockPosition();
        long now = System.currentTimeMillis();

        XRaySpyglassConfig config = XRaySpyglassConfig.getInstance();
        if (!config.wireframe && !config.showRealOreLabel) {
            return;
        }

        // Trigger async scan if necessary
        if ((foundBlocks.isEmpty() || lastScanPos == null || now - lastScanTime > 350 || playerPos.distSqr(lastScanPos) > 4.0)
                && IS_SCANNING.compareAndSet(false, true)) {
            lastScanPos = playerPos;
            lastScanTime = now;
            ClientLevel level = mc.level;

            SCAN_EXECUTOR.submit(() -> {
                try {
                    List<ScannedBlock> scanned = performScan(level, playerPos, config);
                    foundBlocks = scanned;
                } catch (Exception ignored) {
                } finally {
                    IS_SCANNING.set(false);
                }
            });
        }

        // Render detected ores and blocks
        List<ScannedBlock> currentBlocks = foundBlocks;
        for (ScannedBlock scanned : currentBlocks) {
            if (frustum == null || frustum.isVisible(scanned.aabb())) {
                TargetInfo info = scanned.info();

                // 1. 3D Wireframe Bounding Box (stroke only, no solid filled color)
                if (config.wireframe) {
                    GizmoStyle style = GizmoStyle.stroke(info.strokeColor(), 2.0f);
                    Gizmos.cuboid(scanned.pos(), style).setAlwaysOnTop();
                }

                // 2. Real Ore Text & Distance Tag (e.g. "💎 Deepslate Diamond Ore • 14m")
                if (config.showRealOreLabel) {
                    int dist = (int) Math.round(Math.sqrt(scanned.pos().distSqr(playerPos)));
                    String tag = info.label() + " • " + dist + "m";
                    Gizmos.billboardTextOverBlock(tag, scanned.pos(), 0, info.textColor(), 0.015f);
                }
            }
        }
    }

    private static List<ScannedBlock> performScan(ClientLevel level, BlockPos center, XRaySpyglassConfig config) {
        List<ScannedBlock> result = new ArrayList<>();

        int radius = 64;

        int minX = center.getX() - radius;
        int maxX = center.getX() + radius;
        int minY = Math.max(level.getMinY(), center.getY() - radius);
        int maxY = Math.min(level.getMaxY(), center.getY() + radius);
        int minZ = center.getZ() - radius;
        int maxZ = center.getZ() + radius;

        int minChunkX = minX >> 4;
        int maxChunkX = maxX >> 4;
        int minChunkZ = minZ >> 4;
        int maxChunkZ = maxZ >> 4;

        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }

                LevelChunk chunk = level.getChunk(cx, cz);
                LevelChunkSection[] sections = chunk.getSections();

                int startX = Math.max(minX, cx << 4);
                int endX = Math.min(maxX, (cx << 4) + 15);
                int startZ = Math.max(minZ, cz << 4);
                int endZ = Math.min(maxZ, (cz << 4) + 15);

                for (int sectionIdx = 0; sectionIdx < sections.length; sectionIdx++) {
                    LevelChunkSection section = sections[sectionIdx];
                    if (section == null || section.hasOnlyAir()) {
                        continue;
                    }

                    int sectionBottomY = level.getSectionYFromSectionIndex(sectionIdx) << 4;
                    int sectionTopY = sectionBottomY + 15;

                    if (sectionTopY < minY || sectionBottomY > maxY) {
                        continue;
                    }

                    int curMinY = Math.max(minY, sectionBottomY);
                    int curMaxY = Math.min(maxY, sectionTopY);

                    for (int y = curMinY; y <= curMaxY; y++) {
                        for (int z = startZ; z <= endZ; z++) {
                            for (int x = startX; x <= endX; x++) {
                                mutPos.set(x, y, z);
                                BlockState state = section.getBlockState(x & 15, y & 15, z & 15);
                                Block block = state.getBlock();

                                TargetInfo info = TARGET_BLOCKS.get(block);
                                if (info != null) {
                                    // Check filter settings
                                    if (isContainerBlock(block) && !config.showChests) {
                                        continue;
                                    }
                                    if (!isContainerBlock(block) && !isSpawnerBlock(block) && !config.showOres) {
                                        continue;
                                    }

                                    BlockPos immutablePos = mutPos.immutable();
                                    result.add(new ScannedBlock(immutablePos, info, new AABB(immutablePos)));
                                }
                            }
                        }
                    }
                }
            }
        }

        return result;
    }
}
