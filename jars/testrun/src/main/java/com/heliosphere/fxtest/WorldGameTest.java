package com.heliosphere.fxtest;

import com.heliosphere.core.Heliosphere;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** World features: machine fortresses, turrets, planets and the rocket cabin (-Ponly=world[:part,...]). */
public class WorldGameTest implements FabricClientGameTest {
    private final List<String> report = new ArrayList<>();

    @Override
    public void runTest(ClientGameTestContext ctx) {
        String only = System.getProperty("heliosphere.test.only");
        if (only == null || !only.startsWith("world")) return;
        String parts = only.contains(":") ? only.substring(only.indexOf(':') + 1) : "fortress";
        ctx.runOnClient(mc -> { mc.options.languageCode = "zh_cn"; mc.getLanguageManager().setSelected("zh_cn"); mc.reloadResourcePacks(); });
        ctx.waitTicks(60);
        ResourceKey<WorldPreset> solar = ResourceKey.create(Registries.WORLD_PRESET, Heliosphere.id("solar_system"));
        try (TestSingleplayerContext sp = ctx.worldBuilder().adjustSettings(s -> {
            for (WorldCreationUiState.WorldTypeEntry e : s.getNormalPresetList())
                if (e.preset() != null && e.preset().is(solar)) s.setWorldType(e);
            s.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
        }).create()) {
            sp.getClientWorld().waitForChunksRender();
            for (String c : new String[]{"gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false",
                    "weather clear", "time set 6000", "gamemode creative @a"}) sp.getServer().runCommand(c);
            for (String part : parts.split(",")) {
                switch (part) {
                    case "fortress" -> fortress(ctx, sp);
                    case "siege" -> siege(ctx, sp);
                    case "icons" -> icons(ctx, sp);
                    case "rocket" -> rocket(ctx, sp, false);
                    case "room" -> rocket(ctx, sp, true);
                    case "ride" -> ride(ctx, sp);
                    case "giant" -> giant(ctx, sp, "jupiter");
                    case "sam" -> sam(ctx, sp);
                    case "nuke" -> nuke(ctx, sp);
                    case "dodge" -> dodge(ctx, sp);
                    case "spawn" -> spawn(ctx, sp);
                    case "armor" -> armor(ctx, sp);
                    case "neptune" -> giant(ctx, sp, "neptune");
                    case "collapse" -> collapse(ctx, sp);
                    case "battery" -> battery(ctx, sp);
                    case "ammo" -> ammo(ctx, sp);
                    case "airdef" -> airdef(ctx, sp, "buk");
                    case "operate" -> operate(ctx, sp);
                    case "airdef_samp" -> airdef(ctx, sp, "samp");
                    case "airdef_iris" -> airdef(ctx, sp, "iris");
                    case "power" -> power(ctx, sp);
                    case "skins" -> skins(ctx, sp);
                    case "jetpack" -> jetpack(ctx, sp);
                    case "dump" -> dump(ctx, sp);
                    case "recipes" -> recipes(ctx, sp);
                    case "fixes" -> fixes(ctx, sp);
                    case "turrets" -> turrets(ctx, sp);
                    case "startbtn" -> startButton(ctx, sp);
                    case "turretmk" -> turretMk(ctx, sp);
                    case "stack" -> stack(ctx, sp);
                    case "shoulderfx" -> shoulderFx(ctx, sp);
                    case "gear2" -> gear2(ctx, sp);
                    case "alarm" -> alarm(ctx, sp);
                    case "silo" -> silo(ctx, sp);
                    case "turretfx" -> turretFx(ctx, sp);
                    case "jet2" -> jet2(ctx, sp);
                    case "flakshells" -> flakShells(ctx, sp);
                    case "aggro" -> aggro(ctx, sp);
                    case "aggro2" -> aggro2(ctx, sp);
                    case "food" -> food(ctx, sp);
                    case "starch" -> starch(ctx, sp);
                    case "capsule" -> capsule(ctx, sp);
                    case "borer" -> borer(ctx, sp);
                    case "intro" -> intro(ctx, sp);
                    case "cuisine" -> cuisine(ctx, sp);
                    case "bomber" -> bomber(ctx, sp);
                    case "suitjet" -> suitJet(ctx, sp);
                    case "dmg25" -> damage25(ctx, sp);
                    case "perf" -> perf(ctx, sp);
                    case "armor36" -> armour36(ctx, sp);
                    case "ward" -> ward(ctx, sp);
                    case "blastproof" -> blastProof(ctx, sp);
                    case "packrocket" -> packRocket(ctx, sp);
                    case "planetores" -> planetOres(ctx, sp);
                    case "siege11" -> siege11(ctx, sp);
                    case "samnuke" -> samNuke(ctx, sp);
                    case "latesiege" -> {                                  // day 312: what an assault brings now
                        cmd(sp, "execute in minecraft:overworld run tp @p 12200 140 12200");
                        ctx.waitTicks(60);
                        server(sp, s -> s.overworld().setDayTime(312L * 24000 + 6000));
                        cmd(sp, "gamemode survival @a");
                        cmd(sp, "effect give @p minecraft:resistance 300 4");
                        cmd(sp, "hssiege onslaught 14");
                        ctx.waitTicks(600);
                        for (int w = 0; w < 4; w++) { ctx.waitTicks(900); }
                        server(sp, s -> {
                            java.util.Map<String, Integer> kinds = new java.util.TreeMap<>();
                            for (var m : s.overworld().getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, player(s).getBoundingBox().inflate(420)))
                                kinds.merge((m.role() == null ? "?" : m.role().id()) + "(" + (int) m.getMaxHealth() + "hp)", 1, Integer::sum);
                            report.add("[info] day 312 onslaught (difficulty 14), all waves: " + kinds);
                            for (var m : s.overworld().getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, player(s).getBoundingBox().inflate(200))) m.discard();
                        });
                        cmd(sp, "gamemode creative @a");
                    }
                    case "harvest" -> server(sp, s -> {               // blocks that need a tool no tool is right for: they never drop
                        java.util.List<String> bad = new java.util.ArrayList<>();
                        var tools = new net.minecraft.world.item.ItemStack[]{new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE),
                                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_AXE), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SHOVEL),
                                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_HOE), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHEARS)};
                        for (var b : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
                            var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b);
                            if (!id.getNamespace().equals("heliosphere")) continue;
                            var st = b.defaultBlockState();
                            if (!st.requiresCorrectToolForDrops() || st.getDestroySpeed(s.overworld(), net.minecraft.core.BlockPos.ZERO) < 0) continue;
                            boolean ok = false;
                            for (var t : tools) ok |= t.isCorrectToolForDrops(st);
                            if (!ok) bad.add(id.getPath());
                        }
                        report.add("[info] harvest: blocks no tool can drop " + bad.size() + ": " + bad);
                        // a Mk III turret mined with a pickaxe, picked up and set down again
                        ServerPlayer p = player(s);
                        var l = s.overworld();
                        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                        var pos = p.blockPosition().offset(2, 0, 0);
                        l.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
                        l.setBlock(pos, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(com.heliosphere.planets.defense.mk.TurretKind.LASER).defaultBlockState(), 3);
                        ((com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(pos)).adopt(3210, 3, p.getUUID());
                        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
                        boolean broke = p.gameMode.destroyBlock(pos);
                        var drops = l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(2));
                        var it = drops.isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : drops.getFirst().getItem().copy();
                        long[] kept = com.heliosphere.planets.defense.mk.SentryBlock.stored(it);
                        report.add("[info] turret mined with an iron pickaxe: broke " + broke + ", drop " + it + ", kept " + (kept == null ? "nothing" : "Mk " + kept[0] + ", " + kept[1] + " FE"));
                        drops.forEach(net.minecraft.world.entity.Entity::discard);
                        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, it);
                        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos.below()).add(0, 0.5, 0), net.minecraft.core.Direction.UP, pos.below(), false);
                        p.gameMode.useItemOn(p, l, it, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                        if (l.getBlockEntity(pos) instanceof com.heliosphere.planets.defense.mk.SentryBlockEntity be)
                            report.add("[info] set down again: Mk " + be.mk() + ", " + be.energy() + " FE");
                        else report.add("[info] set down again: no turret at " + pos);
                        p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                    });
                    case "death" -> death(ctx, sp);
                    case "pointdef" -> pointDefence(ctx, sp);
                    case "bvr" -> bvr(ctx, sp);
                    case "crew" -> crew(ctx, sp);
                    case "missilecam" -> missileCam(ctx, sp);
                    case "prefabs" -> prefabs(ctx, sp);
                    case "underground" -> underground(ctx, sp);
                    case "portable" -> portable(ctx, sp);
                    case "ores" -> ores(ctx, sp);
                    case "habitat" -> habitat(ctx, sp);
                    case "laoba" -> { cmd(sp, "gamemode survival @a"); ctx.waitTicks(20); server(sp, s -> {
                        ServerPlayer p = player(s);
                        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, net.minecraft.resources.Identifier.fromNamespaceAndPath("heliosphere", "laoba_lunch"));
                        boolean recipe = s.getRecipeManager().byKey(key).isPresent();
                        p.getFoodData().setFoodLevel(4);
                        var st = new net.minecraft.world.item.ItemStack(com.heliosphere.industry.fun.LaoBaLunch.LUNCH, 2);
                        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, st);
                        st.finishUsingItem(p.level(), p);
                        report.add("[info] laoba lunch: recipe " + recipe + ", food 4 -> " + p.getFoodData().getFoodLevel() + ", left " + st.getCount()
                                + ", nausea " + p.hasEffect(net.minecraft.world.effect.MobEffects.NAUSEA) + ", hunger " + p.hasEffect(net.minecraft.world.effect.MobEffects.HUNGER)
                                + ", slowness " + p.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) + ", name " + st.getHoverName().getString());
                    }); ctx.waitTicks(10); shot(ctx, "laoba"); cmd(sp, "gamemode creative @a"); }
                    case "timeline" -> { ctx.waitTicks(60); server(sp, s -> report.add("[info] timeline: asteroid in " + String.format("%.1f", com.heliosphere.core.story.Story.asteroidDays(s))
                            + " days, evolution stage " + com.heliosphere.hostiles.arsenal.Evolution.stage() + ", stage on days 100/200/360: " + com.heliosphere.hostiles.arsenal.Evolution.stage(100)
                            + "/" + com.heliosphere.hostiles.arsenal.Evolution.stage(200) + "/" + com.heliosphere.hostiles.arsenal.Evolution.stage(360)
                            + ", new in stage 12: " + com.heliosphere.hostiles.arsenal.Evolution.newIn(12).stream().map(r -> r.id()).toList())); }
                    default -> extra(ctx, sp, part);
                }
            }
        } catch (Throwable t) {
            StringWriter sw = new StringWriter();
            t.printStackTrace(new PrintWriter(sw));
            report.add("[FAIL] " + sw);
        }
        try { Files.writeString(Path.of("world-test-report.txt"), String.join("\n", report)); } catch (IOException ignored) {}
    }

    /** Hook for further scenarios. */
    private void extra(ClientGameTestContext ctx, TestSingleplayerContext sp, String part) { report.add("[skip] unknown part " + part); }

    private void fortress(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int k = 0;
        for (int tier : new int[]{4, 9, 14}) {
            int R = com.heliosphere.hostiles.fortress.FortressBuilder.radius(tier);
            cmd(sp, "tp @a ~ ~ ~" + (400 + k++ * 500));
            ctx.waitTicks(40);
            sp.getClientWorld().waitForChunksRender();
            cmd(sp, "execute as @p at @p run hsfortress " + tier);
            ctx.waitTicks(tier >= 13 ? 700 : 300);
            int[] c = new int[3];
            server(sp, s -> {
                ServerPlayer p = player(s);
                c[0] = p.getBlockX() + R + 24; c[1] = p.getBlockY(); c[2] = p.getBlockZ();
                p.getAbilities().flying = true; p.onUpdateAbilities();
                p.teleportTo(c[0] - R * 1.1, c[1] + R * 0.9 + 20, c[2] - R * 1.1);
            });
            look(ctx, -45, 35);
            sp.getClientWorld().waitForChunksRender();
            ctx.waitTicks(40);
            shot(ctx, "f" + tier + "_overview");
            server(sp, s -> {
                ServerPlayer p = player(s);
                p.teleportTo(c[0] + 0.5, c[1] + 6, c[2] + R + 14);
            });
            look(ctx, 180, 5);
            ctx.waitTicks(30);
            shot(ctx, "f" + tier + "_gate");
            server(sp, s -> {
                ServerPlayer p = player(s);
                p.teleportTo(c[0] + 6.5, c[1] + 22, c[2] + R / 2.0);
            });
            look(ctx, 160, 30);
            ctx.waitTicks(30);
            shot(ctx, "f" + tier + "_inside");
            server(sp, s -> {
                var l = player(s).level();
                int machines = l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, new net.minecraft.world.phys.AABB(c[0] - R - 10, c[1] - 40, c[2] - R - 10, c[0] + R + 10, c[1] + 80, c[2] + R + 10)).size();
                var fab = com.heliosphere.core.Reg.getBlock("robot_fabricator");
                int fabs = 0;
                for (var b : net.minecraft.core.BlockPos.betweenClosed(c[0] - R - 2, c[1] - 30, c[2] - R - 2, c[0] + R + 2, c[1] + 60, c[2] + R + 2))
                    if (l.getBlockState(b).is(fab)) { fabs++; l.destroyBlock(b, false); }
                report.add("[info] fortress " + tier + " radius " + R + ": machines " + machines + ", fabricators " + fabs);
            });
            cmd(sp, "kill @e[type=!player]");
            ctx.waitTicks(60);
            shot(ctx, "f" + tier + "_conquered");
        }
    }

    /** Natural deployment after forty days on the world clock (the released code counted raw ticks). */
    private void spawn(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "gamerule doMobSpawning true");
        cmd(sp, "time add 960000");
        cmd(sp, "gamemode survival @a");
        cmd(sp, "effect give @a resistance infinite 4 true");
        cmd(sp, "effect give @a regeneration infinite 4 true");
        ctx.waitTicks(2600);
        server(sp, s -> {
            ServerPlayer p = player(s);
            int n = p.level().getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(120)).size();
            report.add("[info] machines deployed near the player after 2 encounter rounds on day 40: " + n);
        });
        shot(ctx, "spawn_day40");
        cmd(sp, "gamemode creative @a");
        cmd(sp, "kill @e[type=!player]");
    }

    /** Every armour set on an armour stand. */
    private void armor(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            int bx = p.getBlockX(), bz = p.getBlockZ();
            int gy = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz + 4);
            for (int dx = -11; dx <= 11; dx++) for (int dz = -2; dz <= 7; dz++) {      // a clean stage in front of the player
                l.setBlock(new net.minecraft.core.BlockPos(bx + dx, gy - 1, bz + dz), net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 3);
                for (int dy = 0; dy < 5; dy++) l.setBlock(new net.minecraft.core.BlockPos(bx + dx, gy + dy, bz + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
            p.teleportTo(bx + 0.5, gy + 1.0, bz + 0.5);
            int i = 0;
            for (var set : com.heliosphere.planets.weapon.armor.ArmorSet.values()) {
                var stand = new net.minecraft.world.entity.decoration.ArmorStand(l, bx - 7.5 + i * 2, gy, bz + 4.5);
                stand.setYRot(180); stand.setYBodyRot(180);
                var items = com.heliosphere.planets.weapon.armor.Armory.PIECES.get(set);
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(items[0]));
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(items[1]));
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(items[2]));
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(items[3]));
                l.addFreshEntity(stand);
                i++;
            }
            p.getAbilities().flying = true; p.onUpdateAbilities();
            p.teleportTo(bx + 0.5, gy + 1.2, bz - 3.5);
        });
        look(ctx, 0, 12);
        ctx.waitTicks(30);
        shot(ctx, "armor_row");
        cmd(sp, "kill @e[type=armor_stand]");
    }

    private void siege(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "gamemode survival @a");
        cmd(sp, "effect give @a resistance infinite 4 true");
        cmd(sp, "effect give @a regeneration infinite 4 true");
        for (String kind : new String[]{"assault", "bombard"}) {
            cmd(sp, "execute as @p at @p run hssiege " + kind + " 7");
            ctx.waitTicks(40);
            shot(ctx, "s_" + kind + "_warn");
            ctx.waitTicks(600);
            look(ctx, 0, -20);
            shot(ctx, "s_" + kind + "_wave");
            ctx.waitTicks(100);
            shot(ctx, "s_" + kind + "_fight");
            cmd(sp, "kill @e[type=!player,type=!item,type=!experience_orb]");
            ctx.waitTicks(1000);
            shot(ctx, "s_" + kind + "_end");
        }
        cmd(sp, "gamemode creative @a");
    }

    /**
     * Photographs every machine against a white and then a black backdrop with the game frozen; the pair gives
     * the colour and the transparency of each pixel (tools/gen/deployer_icons.py makes the item icons).
     */
    private void icons(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] base = new int[3];
        server(sp, s -> {
            ServerPlayer p = player(s);
            base[0] = p.getBlockX(); base[1] = 230; base[2] = p.getBlockZ();
        });
        ctx.runOnClient(mc -> { mc.options.hideGui = true; mc.options.fov().set(30); });
        List<String> ids = new ArrayList<>();
        String only = System.getProperty("heliosphere.test.icons", "");
        for (var r : com.heliosphere.planets.tech.TechCombat.ROLES) if (only.isEmpty() || java.util.Arrays.asList(only.split("\\+")).contains(r.id())) ids.add(r.id());
        report.add("[info] roles " + ids);
        server(sp, s2 -> backdrop(player(s2).level(), base, true));
        server(sp, s2 -> { ServerPlayer p = player(s2); p.teleportTo(base[0] + 0.5, base[1] + 3, base[2] - 12); });
        ctx.waitTicks(40);
        sp.getClientWorld().waitForChunksRender();
        for (String id : ids) {
            double[] box = new double[6];
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = p.level();
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, id, base[0] + 0.5, base[1] + (id.contains("drone") || id.contains("carrier") ? 1.0 : 0), base[2] + 0.5, null);
                if (m == null) { report.add("[FAIL] spawn " + id); return; }
                m.setNoAi(true);
                m.setNoGravity(true);
                m.setYRot(215); m.setYBodyRot(215); m.setYHeadRot(215);
                m.addTag("icon");
            });
            ctx.waitTicks(45);                                   // spawn sparks die away
            server(sp, s -> {
                ServerPlayer p = player(s);
                for (var e : p.level().getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(base[0] - 8, base[1] - 2, base[2] - 8, base[0] + 8, base[1] + 14, base[2] + 8), e -> e.getTags().contains("icon"))) {
                    var bb = e.getBoundingBox();
                    box[0] = bb.minX; box[1] = bb.minY; box[2] = bb.minZ; box[3] = bb.maxX; box[4] = bb.maxY; box[5] = bb.maxZ;
                }
            });
            double cx = (box[0] + box[3]) / 2, cy = (box[1] + box[4]) / 2, cz = (box[2] + box[5]) / 2;
            double h = box[4] - box[1], w = Math.max(box[3] - box[0], box[5] - box[2]);
            double dist = Math.max(h * 1.3, w * 1.6) / 0.536 + 2;
            double pitch = 14;
            server(sp, s -> {
                ServerPlayer p = player(s);
                p.getAbilities().flying = true; p.onUpdateAbilities();
                double eye = cy + Math.sin(Math.toRadians(pitch)) * dist;
                p.teleportTo(cx, eye - p.getEyeHeight(), cz - Math.cos(Math.toRadians(pitch)) * dist);
            });
            look(ctx, 0, (float) pitch);
            ctx.waitTicks(4);
            cmd(sp, "tick freeze");
            for (int pass = 0; pass < 2; pass++) {
                boolean white = pass == 0;
                server(sp, s -> backdrop(player(s).level(), base, white));
                ctx.waitTicks(4);
                sp.getClientWorld().waitForChunksRender();
                ctx.waitTicks(4);
                shot(ctx, "icon_" + id + (white ? "_w" : "_b"));
            }
            cmd(sp, "tick unfreeze");
            server(sp, s -> {
                for (var e : player(s).level().getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(base[0] - 30, base[1] - 5, base[2] - 30, base[0] + 30, base[1] + 30, base[2] + 30), e -> e.getTags().contains("icon")))
                    e.discard();
            });
            ctx.waitTicks(3);
        }
        ctx.runOnClient(mc -> { mc.options.hideGui = false; mc.options.fov().set(70); });
    }

    private static void backdrop(net.minecraft.server.level.ServerLevel l, int[] b, boolean white) {
        var block = (white ? net.minecraft.world.level.block.Blocks.WHITE_CONCRETE : net.minecraft.world.level.block.Blocks.BLACK_CONCRETE).defaultBlockState();
        var m = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int dx = -24; dx <= 24; dx++) {
            for (int dz = -40; dz <= 8; dz++) l.setBlock(m.set(b[0] + dx, b[1] - 1, b[2] + dz), block, 2);
            for (int dy = 0; dy < 26; dy++) l.setBlock(m.set(b[0] + dx, b[1] + dy, b[2] + 8), block, 2);
        }
    }

    /** Places a prebuilt rocket, photographs it, then launches it with the player aboard and records the view. */
    private void rocket(ClientGameTestContext ctx, TestSingleplayerContext sp, boolean quick) {
        String item = System.getProperty("heliosphere.test.rocket", "rocket_qiming_1");
        cmd(sp, "execute in minecraft:overworld run tp @p 300 120 300");
        cmd(sp, "gamemode creative @a");
        ctx.waitTicks(40);
        sp.getClientWorld().waitForChunksRender();
        int[] at = new int[3];
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            int x = p.getBlockX() + 12, z = p.getBlockZ();
            int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) {
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + dx, y - 1, z + dz), net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
                for (int dy = 0; dy < 60; dy++) l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + dx, y + dy, z + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            }
            at[0] = x; at[1] = y; at[2] = z;
            var stack = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get(item));
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            var hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(x + 0.5, y, z + 0.5), net.minecraft.core.Direction.UP,
                    new net.minecraft.core.BlockPos(x, y - 1, z), false);
            var r = stack.useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
            report.add("[info] place rocket: " + r);
        });
        ctx.waitTicks(20);
        for (int i = 0; i < 3; i++) {
            int k = i;
            server(sp, s -> {
                ServerPlayer p = player(s);
                p.getAbilities().flying = true; p.onUpdateAbilities();
                double a = Math.toRadians(30 + k * 120), d = 14 + k * 6;
                p.teleportTo(at[0] + 0.5 + Math.sin(a) * d, at[1] + 4 + k * 6, at[2] + 0.5 - Math.cos(a) * d);
                p.setYRot((float) (Math.toDegrees(-a)) + 180 - 180);
            });
            float yaw = (float) -(30 + k * 120) + 180;
            look(ctx, yaw - 180, 8 - k * 4);
            ctx.waitTicks(20);
            sp.getClientWorld().waitForChunksRender();
            shot(ctx, "r_exterior_" + k);
        }
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var list = l.getEntitiesOfClass(com.heliosphere.rocketry.entity.RocketEntity.class, new net.minecraft.world.phys.AABB(at[0] - 10, at[1] - 4, at[2] - 10, at[0] + 10, at[1] + 60, at[2] + 10));
            report.add("[info] rockets: " + list.size());
            if (list.isEmpty()) return;
            var rocket = list.get(0);
            report.add("[info] parts: " + rocket.structure().parts().stream().map(com.heliosphere.rocketry.entity.RocketStructure.Part::spec).toList());
            p.getAbilities().flying = false; p.onUpdateAbilities();
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.teleportTo(at[0] + 3.5, at[1], at[2] + 0.5);
            var res = rocket.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            report.add("[info] right-click: " + res + " tags " + rocket.getTags());
            report.add("[info] launched, phase " + rocket.phase() + ", vehicle " + p.getVehicle());
        });
        cmd(sp, "effect give @a resistance infinite 4 true");
        ctx.waitTicks(60);
        java.util.function.Consumer<String> where = tag -> { server(sp, s -> {
            ServerPlayer p = player(s);
            var r = com.heliosphere.rocketry.cabin.FlightRoom.rocketOf(p);
            report.add("[info] " + tag + ": player " + p.level().dimension().identifier() + " " + String.format("%.1f %.1f %.1f", p.getX(), p.getY(), p.getZ())
                    + " room " + com.heliosphere.rocketry.cabin.FlightRoom.inRoom(p) + " vehicle " + (p.getVehicle() == null ? "-" : p.getVehicle().getClass().getSimpleName())
                    + (r == null ? " rocket ?" : " rocket phase " + r.phase() + " " + r.level().dimension().identifier() + String.format(" y %.0f", r.getY()) + " tags " + r.getTags())
                    + " || " + com.heliosphere.rocketry.cabin.FlightRoom.debug(p) + " || " + fields(r));
        }); try { Files.writeString(Path.of("world-test-report.txt"), String.join("\n", report)); } catch (IOException ignored) {} };
        where.accept("boarded");
        ctx.runOnClient(mc -> {
            double t = mc.level.getGameTime() / 24000.0;
            var o = com.heliosphere.core.client.sky.ClientNav.observer(t);
            var e = com.heliosphere.core.celestial.OrbitMath.position(com.heliosphere.core.celestial.SolarSystem.get("earth"), t);
            report.add("[info] nav: observer-earth " + o.sub(e) + " |earth| " + e.length() + " focus " + (com.heliosphere.core.client.sky.ClientNav.focus() == null ? "-" : com.heliosphere.core.client.sky.ClientNav.focus().id)
                    + " room " + com.heliosphere.rocketry.cabin.client.FlightRoomClient.active());
        });
        look(ctx, 0, 5);
        shot(ctx, "r_room_board");
        ctx.runOnClient(mc -> mc.options.keyUp.setDown(true));
        ctx.waitTicks(15);
        ctx.runOnClient(mc -> mc.options.keyUp.setDown(false));
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(true));
        ctx.waitTicks(4);
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(false));
        where.accept("walked");
        look(ctx, 180, 10);
        ctx.waitTicks(10);
        shot(ctx, "r_room_back");
        look(ctx, 0, 30);
        server(sp, s -> {                                   // pull the launch lever on the console, as a player would
            ServerPlayer p = player(s);
            var lever = com.heliosphere.rocketry.cabin.FlightRoom.lever(p);
            if (lever == null) { report.add("[FAIL] no lever"); return; }
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(lever), net.minecraft.core.Direction.UP, lever, false);
            var r = p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            report.add("[info] lever pulled: " + r + " state " + p.level().getBlockState(lever));
        });
        int[] times = quick ? new int[]{200, 700, 1200} : new int[]{200, 400, 600, 900, 1200, 1600};
        int last = 0;
        for (int i = 0; i < times.length; i++) {
            ctx.waitTicks(times[i] - last);
            last = times[i];
            where.accept("ascent t" + times[i]);
            ctx.runOnClient(mc -> report.add("[info] deck: darken " + com.heliosphere.rocketry.cabin.client.DeckView.skyDarken() + " onDeck " + com.heliosphere.rocketry.cabin.client.DeckView.onDeck()
                    + " dim " + mc.level.dimension().identifier() + " sky live " + com.heliosphere.core.client.sky.SkyHooks.live()));
            if (i % 2 == 1) look(ctx, 180, 75); else look(ctx, 0, 8);     // out of the front window / down through the deck glass
            ctx.waitTicks(3);
            shot(ctx, "r_ascent_" + i);
        }
        if (quick) {
            server(sp, s -> { ServerPlayer p = player(s); var lv = com.heliosphere.rocketry.cabin.FlightRoom.lever(p);
                if (lv != null) p.teleportTo(lv.getX() + 0.5, lv.getY() - 1, lv.getZ() - 1.5); });
            ctx.runOnClient(mc -> {
                double t = mc.level.getGameTime() / 24000.0;
                var o = com.heliosphere.core.client.sky.ClientNav.observer(t);
                var e = com.heliosphere.core.celestial.OrbitMath.position(com.heliosphere.core.celestial.SolarSystem.get("earth"), t);
                report.add("[info] nav later: observer-earth " + o.sub(e) + " room " + com.heliosphere.rocketry.cabin.client.FlightRoomClient.active());
            });
            server(sp, s -> { ServerPlayer p = player(s); var lv = com.heliosphere.rocketry.cabin.FlightRoom.lever(p);
                if (lv != null) p.teleportTo(lv.getX() + 1.0, lv.getY() - 1, lv.getZ() - 3.0); });
            look(ctx, 0, 12); ctx.waitTicks(10); shot(ctx, "r_room_window_front");
            look(ctx, 0, 35); ctx.waitTicks(10); shot(ctx, "r_room_window_down");
            server(sp, s -> { ServerPlayer p = player(s); var lv = com.heliosphere.rocketry.cabin.FlightRoom.lever(p);
                if (lv != null) p.teleportTo(lv.getX() + 0.5, lv.getY() - 1, lv.getZ() - 3.6); });
            look(ctx, 180, 88); ctx.waitTicks(10); shot(ctx, "r_room_deck_glass");
            look(ctx, 90, 20); ctx.waitTicks(10); shot(ctx, "r_room_side_window");
            where.accept("end");
            return;
        }
        boolean landed = false, cruiseShot = false;
        int descentShots = 0;
        for (int i = 0; i < 70 && !landed; i++) {
            ctx.waitTicks(descentShots > 0 ? 100 : 200);
            int[] st = new int[3];
            server(sp, s -> {
                ServerPlayer p = player(s);
                var r = com.heliosphere.rocketry.cabin.FlightRoom.rocketOf(p);
                st[0] = r == null ? -1 : r.phase();
                st[1] = com.heliosphere.rocketry.cabin.FlightRoom.inRoom(p) ? 1 : 0;
                st[2] = p.level().dimension().identifier().getPath().equals("moon") ? 1 : 0;
            });
            where.accept("flight +" + i);
            if (st[0] == 5 && !cruiseShot) { shot(ctx, "r_cruise"); cruiseShot = true; }
            if (st[0] == 6 && st[1] == 1 && descentShots < 4) { look(ctx, descentShots * 90, 25); shot(ctx, "r_descent_" + descentShots++); }
            if (st[2] == 1 && st[1] == 0 && (st[0] == -1 || st[0] == 0)) { landed = true; ctx.waitTicks(40); shot(ctx, "r_landed"); }
        }
        server(sp, s -> {
            ServerPlayer p = player(s);
            var rocket = p.getVehicle();
            p.stopRiding();
            if (rocket != null) rocket.discard();
            p.teleportTo(s.overworld(), 300.5, 120, 300.5, java.util.Set.of(), 0, 0, true);
        });
        cmd(sp, "gamemode creative @a");
        ctx.waitTicks(40);
    }

    /** Visits a giant planet from the top haze down to the ocean. */
    private void giant(ClientGameTestContext ctx, TestSingleplayerContext sp, String planet) {
        cmd(sp, "gamemode creative @a");
        cmd(sp, "effect give @a fire_resistance infinite 0 true");
        cmd(sp, "effect give @a resistance infinite 4 true");
        int[][] stops = {{1160, 20}, {700, -30}, {330, 10}, {262, -5}, {-100, 10}, {-560, 0}, {-660, 30}, {-1960, 45}};
        for (int[] st : stops) {
            cmd(sp, "execute in heliosphere:" + planet + " run tp @p 40 " + st[0] + " 40");
            server(sp, s -> { ServerPlayer p = player(s); p.getAbilities().flying = true; p.onUpdateAbilities(); });
            look(ctx, 30, st[1]);
            ctx.waitTicks(60);
            sp.getClientWorld().waitForChunksRender();
            ctx.waitTicks(20);
            shot(ctx, "g_" + planet + "_" + st[0]);
            server(sp, s -> {
                ServerPlayer p = player(s);
                report.add("[info] " + planet + " y " + p.getY() + " T " + com.heliosphere.core.env.Environment.temperatureC(p.level(), p.blockPosition())
                        + " block below " + p.level().getBlockState(p.blockPosition().below(3)));
            });
        }
    }

    /** Three batteries (radar + launcher each) on a flat range; drones come in from the north. */
    private void sam(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            for (int dx = -30; dx <= 30; dx++) for (int dz = -20; dz <= 20; dz++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, y - 1, z0 + dz), net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int dy = 0; dy < 20; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, y + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            o[0] = x0; o[1] = y; o[2] = z0;
            String[][] batteries = {{"buk_tads", "buk_telar"}, {"samp_tads", "samp_tel"}, {"iris_tads", "iris_tel"}};
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 2; j++) {
                    var pos = new net.minecraft.core.BlockPos(x0 - 18 + i * 18 + (j == 0 ? -3 : 3), y, z0 + 6);
                    sam((net.minecraft.server.level.ServerLevel) l, com.heliosphere.planets.defense.sam.SamKind.byId(batteries[i][j]), pos, p, null);
                }
            }
            p.getAbilities().flying = true; p.onUpdateAbilities();
            p.teleportTo(x0 + 0.5, y + 7, z0 + 24.5);
        });
        look(ctx, 180, 12);
        ctx.waitTicks(40);
        sp.getClientWorld().waitForChunksRender();
        shot(ctx, "sam_batteries");
        server(sp, s -> {
            ServerPlayer p = player(s);
            p.teleportTo(o[0] + 9.5, o[1] + 3, o[2] + 14.5);
        });
        look(ctx, 160, 8);
        ctx.waitTicks(10);
        shot(ctx, "sam_close");
        // targets: drones approaching from the north at altitude
        server(sp, s -> {
            var l = player(s).level();
            String[] ids = {"plasma_drone", "hunter_drone", "missile_drone", "plasma_drone", "assault_drone", "hunter_drone"};
            for (int i = 0; i < ids.length; i++) {
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, ids[i], o[0] - 40 + i * 16, o[1] + 30 + (i % 3) * 8, o[2] - 90 - (i % 2) * 20, null);
                if (m != null) { m.setNoAi(false); m.setDeltaMovement(0, 0, 0.4); }
            }
        });
        server(sp, s -> {
            ServerPlayer p = player(s);
            p.teleportTo(o[0] + 0.5, o[1] + 10, o[2] + 30.5);
        });
        look(ctx, 180, -12);
        int[] waits = {30, 20, 20, 30, 40, 60, 80};
        for (int i = 0; i < waits.length; i++) {
            ctx.waitTicks(waits[i]);
            shot(ctx, "sam_engage_" + i);
        }
        server(sp, s -> {
            var l = player(s).level();
            int alive = 0;
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, new net.minecraft.world.phys.AABB(o[0] - 200, o[1] - 50, o[2] - 250, o[0] + 200, o[1] + 150, o[2] + 100))) alive++;
            report.add("[info] drones left after engagement: " + alive);
        });
        cmd(sp, "kill @e[type=!player]");
    }

    /**
     * The nuke on natural ground. Every block around ground zero is recorded before the blast; afterwards any block
     * that appeared where there was air, with air under it, is debris left hanging (the old bowl).
     */
    private void nuke(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        final int R = 90, DOWN = 50, UP = 70;
        java.util.BitSet[] before = new java.util.BitSet[1];
        cmd(sp, "execute in minecraft:overworld run tp @p 1200 140 300");
        ctx.waitTicks(60);
        sp.getClientWorld().waitForChunksRender();
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            for (int cx = (x0 - R) >> 4; cx <= (x0 + R) >> 4; cx++) for (int cz = (z0 - R) >> 4; cz <= (z0 + R) >> 4; cz++) l.getChunk(cx, cz);
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            o[0] = x0; o[1] = g; o[2] = z0;
            java.util.BitSet air = new java.util.BitSet();
            int n = 0;
            for (int dx = -R; dx <= R; dx++) for (int dz = -R; dz <= R; dz++) for (int dy = -DOWN; dy <= UP; dy++, n++)
                if (l.getBlockState(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz)).isAir()) air.set(n);
            before[0] = air;
            report.add("[info] nuke ground zero " + x0 + " " + g + " " + z0);
            p.getAbilities().flying = true; p.onUpdateAbilities();
            p.teleportTo(x0 - 160.5, g + 60, z0 + 0.5);
            var look = new net.minecraft.world.phys.Vec3(160, -60, 0).normalize();
            com.heliosphere.planets.defense.sam.GuidedMissile.launch(l, com.heliosphere.planets.defense.sam.MissileSpec.NUKE_ROCKET, p,
                    com.heliosphere.planets.defense.sam.GuidedMissile.Side.DEFENCE, null, p.getEyePosition().add(look.scale(2)), look, 0, 0);
        });
        cmd(sp, "effect give @a resistance infinite 4 true");
        look(ctx, -90, 20);
        ctx.waitTicks(25);
        shot(ctx, "nuke_flight");
        ctx.waitTicks(1500);
        server(sp, s -> {
            var l = s.overworld();
            int x0 = o[0], g = o[1], z0 = o[2];
            int n = 0, created = 0, hanging = 0, carved = 0;
            java.util.Map<String, Integer> kinds = new java.util.TreeMap<>();
            List<String> samples = new ArrayList<>();
            for (int dx = -R; dx <= R; dx++) for (int dz = -R; dz <= R; dz++) for (int dy = -DOWN; dy <= UP; dy++, n++) {
                var pos = new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz);
                var st = l.getBlockState(pos);
                boolean wasAir = before[0].get(n);
                if (!wasAir && st.isAir()) carved++;
                if (!wasAir || st.isAir() || !st.getFluidState().isEmpty() || st.is(net.minecraft.tags.BlockTags.FIRE)) continue;
                created++;
                if (dy > -DOWN && l.getBlockState(pos.below()).isAir() && st.isSolid()) {
                    hanging++;
                    kinds.merge(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath(), 1, Integer::sum);
                    if (samples.size() < 8) samples.add(dx + "," + dy + "," + dz);
                }
            }
            report.add("[info] nuke: blocks removed " + carved + ", blocks created in air " + created + ", of them hanging over air " + hanging + " " + kinds + " e.g. " + samples);
            ServerPlayer p = player(s);
            p.teleportTo(x0 - 70.5, g + 45, z0 + 0.5);
        });
        ctx.runOnClient(mc -> {                                     // clear the cloud so the ground can be seen
            mc.particleEngine.clearParticles();
            try {
                var f = com.heliosphere.core.client.fx.FxEngine.class.getDeclaredField("LIVE");
                f.setAccessible(true);
                ((java.util.List<?>) f.get(null)).clear();
            } catch (ReflectiveOperationException ignored) {}
        });
        look(ctx, -90, 30);
        ctx.waitTicks(80);
        sp.getClientWorld().waitForChunksRender();
        shot(ctx, "nuke_crater");
        look(ctx, -60, 40);
        ctx.waitTicks(20);
        shot(ctx, "nuke_crater2");
    }

    /** Machine missiles of three levels against a player standing in the open: they hit, but cover saves you. */
    private void dodge(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "gamemode survival @a");
        cmd(sp, "effect give @a resistance infinite 3 true");
        cmd(sp, "effect give @a regeneration infinite 4 true");
        for (int tier : new int[]{2, 6, 10}) {
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = p.level();
                p.getAbilities().flying = false; p.onUpdateAbilities();
                var mob = com.heliosphere.planets.tech.TechCombat.spawn(l, tier >= 9 ? "colossus" : tier >= 5 ? "hunter_drone" : "missile_drone",
                        p.getX() + 30, p.getY() + 12, p.getZ(), null);
                if (mob != null) {
                    mob.setNoAi(true);
                    var dir = p.getEyePosition().subtract(mob.getEyePosition()).normalize().add(0, 0.5, 0);
                    com.heliosphere.planets.defense.sam.GuidedMissile.launch(l, com.heliosphere.planets.defense.sam.MissileSpec.machine(tier), mob,
                            com.heliosphere.planets.defense.sam.GuidedMissile.Side.MACHINE, p, mob.getEyePosition(), dir, 10, tier);
                }
            });
            look(ctx, -90, -10);
            ctx.waitTicks(12);
            shot(ctx, "dodge_t" + tier + "_flight");
            ctx.waitTicks(40);
            look(ctx, -90, 30);
            shot(ctx, "dodge_t" + tier + "_after");
            cmd(sp, "kill @e[type=!player,type=!item]");
            ctx.waitTicks(10);
        }
        cmd(sp, "gamemode creative @a");
    }

    /** Doomsday with a player in the Nether: warnings, the collapse, death; then portals shatter in the overworld. */
    private void collapse(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        var OBS = net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState();
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX() + 8, z0 = p.getBlockZ() + 8;
            int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x0, z0) + 1;
            o[0] = x0; o[1] = y; o[2] = z0;
            for (int f = 0; f < 2; f++) {                              // two obsidian frames, 4 wide and 5 tall, along X
                int fx = x0 + f * 8;
                for (int i = 0; i < 4; i++) for (int j = 0; j < 5; j++)
                    l.setBlock(new net.minecraft.core.BlockPos(fx + i, y + j, z0), (i == 0 || i == 3 || j == 0 || j == 4) ? OBS
                            : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
            l.setBlock(new net.minecraft.core.BlockPos(x0 + 1, y + 1, z0), net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState(), 3);
            report.add("[info] portal lit before the collapse: " + l.getBlockState(new net.minecraft.core.BlockPos(x0 + 1, y + 2, z0)).is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL));
            // an End portal (3x3 sheet in a frame ring) further along
            int ex = x0 + 20;
            for (int i = -1; i <= 3; i++) for (int j = -1; j <= 3; j++) {
                boolean ring = (i == -1 || i == 3) != (j == -1 || j == 3);
                var pos = new net.minecraft.core.BlockPos(ex + i, y, z0 + j);
                if (ring) l.setBlock(pos, net.minecraft.world.level.block.Blocks.END_PORTAL_FRAME.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.EndPortalFrameBlock.HAS_EYE, true), 3);
                else if (i >= 0 && i <= 2 && j >= 0 && j <= 2) l.setBlock(pos, net.minecraft.world.level.block.Blocks.END_PORTAL.defaultBlockState(), 3);
            }
            // the asteroid is due in 70 seconds
            var story = s.getCommandStorage().get(Heliosphere.id("story"));
            story.putInt("asteroid", 1);
            story.putDouble("asteroid_due", (l.getGameTime() + 1400) / 24000.0);
            s.getCommandStorage().set(Heliosphere.id("story"), story);
            var nether = s.getLevel(net.minecraft.world.level.Level.NETHER);
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                for (int yy = 101; yy <= 104; yy++) nether.setBlock(new net.minecraft.core.BlockPos(dx, yy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                nether.setBlock(new net.minecraft.core.BlockPos(dx, 100, dz), net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
            p.getAbilities().flying = false; p.onUpdateAbilities();
            p.teleportTo(nether, 0.5, 101, 0.5, java.util.Set.of(), 0, 0, true);
        });
        cmd(sp, "gamemode survival @a");
        ctx.waitTicks(60);
        sp.getClientWorld().waitForChunksRender();
        look(ctx, 0, 10);
        shot(ctx, "collapse_warning");
        ctx.waitTicks(1400 - 60 - 160);
        shot(ctx, "collapse_countdown");
        ctx.waitTicks(160 + 70);
        shot(ctx, "collapse_tearing");
        ctx.waitTicks(150);
        shot(ctx, "collapse_death");
        server(sp, s -> {
            ServerPlayer p = player(s);
            report.add("[info] player after the collapse: dead=" + p.isDeadOrDying() + " dim=" + p.level().dimension().identifier());
            var story = s.getCommandStorage().get(Heliosphere.id("story"));
            report.add("[info] story started=" + story.contains("impact_winter_started") + " collapse_at=" + story.contains("dimension_collapse_at"));
        });
        ctx.runOnClient(mc -> { if (mc.player != null) mc.player.respawn(); });
        ctx.waitTicks(60);
        cmd(sp, "gamemode creative @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            p.teleportTo(l, o[0] + 10.5, o[1] + 1, o[2] - 14.5, java.util.Set.of(), 0, 15, true);
            p.getAbilities().flying = true; p.onUpdateAbilities();
            // touch the old Nether portal and drop something into the End portal; light the second frame
            var pig = net.minecraft.world.entity.EntityType.PIG.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            pig.setNoAi(true); pig.setPos(o[0] + 1.5, o[1] + 1, o[2] + 0.5); l.addFreshEntity(pig);
            var pig2 = net.minecraft.world.entity.EntityType.PIG.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            pig2.setPos(o[0] + 21.5, o[1] + 1.2, o[2] + 1.5); l.addFreshEntity(pig2);
            l.setBlock(new net.minecraft.core.BlockPos(o[0] + 9, o[1] + 1, o[2]), net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState(), 3);
        });
        ctx.waitTicks(30);
        server(sp, s -> {
            var l = s.overworld();
            int nether = 0, end = 0, crying = 0;
            for (int dx = -2; dx <= 26; dx++) for (int dy = -1; dy <= 6; dy++) for (int dz = -2; dz <= 4; dz++) {
                var st = l.getBlockState(new net.minecraft.core.BlockPos(o[0] + dx, o[1] + dy, o[2] + dz));
                if (st.is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL)) nether++;
                if (st.is(net.minecraft.world.level.block.Blocks.END_PORTAL)) end++;
                if (st.is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN)) crying++;
            }
            report.add("[info] after the collapse: nether portal blocks=" + nether + " end portal blocks=" + end + " cracked obsidian=" + crying);
        });
        ctx.waitTicks(20);
        shot(ctx, "collapse_portals");
    }

    /** A difficulty-9 fortress shoots down a tactical nuke and a guided missile fired at it from 350 blocks away. */
    private void pointDefence(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 9000 240 9000");
        cmd(sp, "effect give @a resistance infinite 4 true");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            o[0] = p.getBlockX() + 60; o[2] = p.getBlockZ();
            var l = s.overworld();
            var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
            for (int dx = -70; dx <= 70; dx++) for (int dz = -70; dz <= 70; dz++)        // open ground up in the air: no sea, no hills
                l.setBlock(new net.minecraft.core.BlockPos(o[0] + dx, 230, o[2] + dz), stone, 2);
            com.heliosphere.hostiles.fortress.Fortresses.forceAt(l, o[0], o[2], 9);
            p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        ctx.waitTicks(400);                                                        // built over a few seconds
        java.util.List<net.minecraft.core.BlockPos> aa = new java.util.ArrayList<>();
        server(sp, s -> {
            var l = s.overworld();
            o[1] = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o[0], o[2]);
            o[1] = 231;
            for (var q : net.minecraft.core.BlockPos.betweenClosed(o[0] - 50, o[1] - 5, o[2] - 50, o[0] + 50, o[1] + 70, o[2] + 50))
                if (l.getBlockState(q).is(com.heliosphere.hostiles.fortress.Fortresses.POINT_DEFENCE)) aa.add(q.immutable());
            report.add("[info] point defence launchers in the difficulty-9 fortress: " + aa.size() + " at " + aa + ", keep top y " + o[1]);
            ServerPlayer p = player(s);
            p.teleportTo(o[0] + 380.5, o[1] + 70, o[2] + 0.5);                 // well away: the fortress is not kept loaded by the player
            p.setYRot(90); p.setXRot(4);
        });
        look(ctx, 90, 4);
        ctx.waitTicks(40);
        int[] seen = new int[2];
        java.util.UUID[] nuke = new java.util.UUID[2];
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            net.minecraft.world.phys.Vec3 from = new net.minecraft.world.phys.Vec3(o[0] + 340, o[1] + 40, o[2] + 0.5);
            net.minecraft.world.phys.Vec3 at = new net.minecraft.world.phys.Vec3(o[0] + 0.5, o[1] + 4, o[2] + 0.5);
            var n = com.heliosphere.planets.defense.sam.GuidedMissile.launch(l, com.heliosphere.planets.defense.sam.MissileSpec.NUKE_ROCKET, p,
                    com.heliosphere.planets.defense.sam.GuidedMissile.Side.DEFENCE, null, from, at.subtract(from), 0f, 0);
            nuke[0] = n.getUUID();
            var dummy = net.minecraft.world.entity.EntityType.ZOMBIE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            dummy.setPos(o[0] + 8, o[1] + 1, o[2] + 8); dummy.setNoAi(true); dummy.setPersistenceRequired(); l.addFreshEntity(dummy);
            var m = com.heliosphere.planets.defense.sam.GuidedMissile.launch(l, com.heliosphere.planets.defense.sam.MissileSpec.PLAYER, p,
                    com.heliosphere.planets.defense.sam.GuidedMissile.Side.DEFENCE, dummy, from.add(0, -10, 6), new net.minecraft.world.phys.Vec3(-1, 0.1, 0), 40f, 0);
            nuke[1] = m.getUUID();
        });
        int before = com.heliosphere.planets.defense.sam.GuidedMissile.shotDownCount;
        com.heliosphere.planets.defense.sam.GuidedMissile.closestMiss = Double.MAX_VALUE;
        boolean[] gone = new boolean[1];
        boolean shotTaken = false;
        for (int i = 0; i < 300 && !gone[0]; i++) {                              // until both are gone (the server may lag behind)
            ctx.waitTicks(2);
            server(sp, s -> {
                var l = s.overworld();
                var up = l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, new net.minecraft.world.phys.AABB(o[0] - 500, o[1] - 50, o[2] - 500, o[0] + 500, o[1] + 400, o[2] + 500),
                        x -> x.spec() == com.heliosphere.planets.defense.sam.MissileSpec.INTERCEPTOR).size();
                seen[1] = up;
                seen[0] = Math.max(seen[0], up);
                gone[0] = l.getEntity(nuke[0]) == null && l.getEntity(nuke[1]) == null;
            });
            if (!shotTaken && seen[1] > 0) { shot(ctx, "pointdef_intercept"); shotTaken = true; }
        }
        server(sp, s -> {
            var l = s.overworld();
            var keep = l.getBlockState(new net.minecraft.core.BlockPos(o[0], o[1] - 1, o[2]));
            report.add("[info] point defence: shot down " + (com.heliosphere.planets.defense.sam.GuidedMissile.shotDownCount - before) + " of 2, closest miss "
                    + String.format("%.1f", com.heliosphere.planets.defense.sam.GuidedMissile.closestMiss) + ", interceptors in the air at once " + seen[0] + ", nuke still flying " + (l.getEntity(nuke[0]) != null)
                    + ", guided missile still flying " + (l.getEntity(nuke[1]) != null) + ", fortress centre block " + keep.getBlock());
        });
        shot(ctx, "pointdef_after");
    }

    /** Every machine recipe and every item of the mod, as the running game has them (for the guide's encyclopedia). */
    private void dump(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        server(sp, s -> {
            com.heliosphere.core.machine.MachineType.ensureLoaded();
            StringBuilder b = new StringBuilder("{\"machines\": [");
            boolean first = true;
            for (var t : com.heliosphere.core.machine.MachineType.all()) {
                for (var r : t.recipes()) {
                    if (!first) b.append(",\n");
                    first = false;
                    b.append("{\"m\": \"heliosphere:").append(t.id).append("\", \"i\": [");
                    for (int k = 0; k < r.inputs.size(); k++) {
                        var in = r.inputs.get(k);
                        String id = in.item() != null ? net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(in.item()).toString() : "#" + in.tag().location();
                        b.append(k > 0 ? ", " : "").append("[\"").append(id).append("\", ").append(in.count()).append("]");
                    }
                    b.append("], \"o\": [");
                    for (int k = 0; k < r.outputs.size(); k++) {
                        var o = r.outputs.get(k);
                        try {
                            var f = o.getClass().getDeclaredField("stack"); f.setAccessible(true);
                            var st = (net.minecraft.world.item.ItemStack) f.get(o);
                            var c = o.getClass().getDeclaredField("chance"); c.setAccessible(true);
                            b.append(k > 0 ? ", " : "").append("[\"").append(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem())).append("\", ").append(st.getCount()).append(", ").append(c.getFloat(o)).append("]");
                        } catch (ReflectiveOperationException e) { b.append("[]"); }
                    }
                    b.append("], \"t\": ").append(r.ticks / 20.0).append(", \"p\": ").append(r.power).append("}");
                }
            }
            b.append("],\n\"items\": [");
            first = true;
            for (var id : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()) {
                if (!id.getNamespace().equals("heliosphere")) continue;
                b.append(first ? "" : ", ").append("\"").append(id).append("\"");
                first = false;
            }
            b.append("]}");
            try { Files.writeString(Path.of("game-recipes.json"), b.toString()); } catch (IOException e) { report.add("[FAIL] dump " + e); }
            report.add("[info] dumped machine recipes and items");
        });
    }

    /** Every crafting and furnace recipe as the game loaded it (run-fx/game-crafting.json), and each heliosphere crafting recipe
     *  tried in a crafting grid with the first item of every slot: reports any that gives another recipe's result instead. */
    private void recipes(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        server(sp, s -> {
            var level = s.overworld();
            var reg = net.minecraft.core.registries.BuiltInRegistries.ITEM;
            java.util.function.Function<java.util.Optional<net.minecraft.world.item.crafting.Ingredient>, String> ing = o -> {
                if (o.isEmpty()) return "[]";
                StringBuilder q = new StringBuilder("[");
                o.get().items().forEach(h -> q.append(q.length() > 1 ? "," : "").append('"').append(h.unwrapKey().map(k -> k.identifier().toString()).orElse("?")).append('"'));
                return q.append("]").toString();
            };
            StringBuilder b = new StringBuilder("[");
            int conflicts = 0, tried = 0;
            for (var holder : s.getRecipeManager().getRecipes()) {
                var r = holder.value();
                String id = holder.id().identifier().toString();
                String type = net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER.getKey(r.getSerializer()).toString();
                java.util.List<java.util.Optional<net.minecraft.world.item.crafting.Ingredient>> slots;
                int w = 0, h = 0;
                net.minecraft.world.item.ItemStack out;
                if (r instanceof net.minecraft.world.item.crafting.ShapedRecipe sr) { slots = sr.getIngredients(); w = sr.getWidth(); h = sr.getHeight(); out = sr.assemble(net.minecraft.world.item.crafting.CraftingInput.EMPTY, s.registryAccess()); }
                else if (r instanceof net.minecraft.world.item.crafting.ShapelessRecipe sl) {
                    slots = new java.util.ArrayList<>();
                    for (var i : sl.placementInfo().ingredients()) slots.add(java.util.Optional.of(i));
                    out = sl.assemble(net.minecraft.world.item.crafting.CraftingInput.EMPTY, s.registryAccess());
                } else if (r instanceof net.minecraft.world.item.crafting.AbstractCookingRecipe cr) {
                    slots = java.util.List.of(java.util.Optional.of(cr.input()));
                    out = cr.assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(net.minecraft.world.item.ItemStack.EMPTY), s.registryAccess());
                } else continue;
                b.append(b.length() > 1 ? ",\n" : "").append("{\"id\":\"").append(id).append("\",\"type\":\"").append(type).append("\",\"w\":").append(w).append(",\"h\":").append(h)
                        .append(",\"out\":\"").append(reg.getKey(out.getItem())).append("\",\"n\":").append(out.getCount()).append(",\"in\":[");
                for (int k = 0; k < slots.size(); k++) b.append(k > 0 ? "," : "").append(ing.apply(slots.get(k)));
                b.append("]");
                if (id.startsWith("heliosphere:") && r instanceof net.minecraft.world.item.crafting.CraftingRecipe) {
                    java.util.List<net.minecraft.world.item.ItemStack> grid = new java.util.ArrayList<>();
                    int gw = w > 0 ? w : 3, gh = w > 0 ? h : (slots.size() + 2) / 3;
                    boolean ok = true;
                    for (int k = 0; k < gw * gh; k++) {
                        if (k >= slots.size() || slots.get(k).isEmpty()) { grid.add(net.minecraft.world.item.ItemStack.EMPTY); continue; }
                        var first = slots.get(k).get().items().findFirst();
                        if (first.isEmpty()) { ok = false; break; }
                        grid.add(new net.minecraft.world.item.ItemStack(first.get()));
                    }
                    if (ok) {
                        tried++;
                        var input = net.minecraft.world.item.crafting.CraftingInput.of(gw, gh, grid);
                        var got = s.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
                        String gotId = got.map(x -> x.id().identifier().toString()).orElse("none");
                        String gotOut = got.map(x -> reg.getKey(x.value().assemble(input, s.registryAccess()).getItem()).toString()).orElse("none");
                        if (!gotOut.equals(reg.getKey(out.getItem()).toString())) {
                            conflicts++;
                            report.add("[warn] recipe " + id + " (" + reg.getKey(out.getItem()) + ") is shadowed by " + gotId + " -> " + gotOut);
                        }
                        b.append(",\"got\":\"").append(gotId).append("\"");
                    } else b.append(",\"emptyslot\":true");
                }
                b.append("}");
            }
            b.append("]");
            try { Files.writeString(Path.of("game-crafting.json"), b.toString()); } catch (IOException e) { report.add("[FAIL] recipes " + e); }
            report.add("[info] recipes: " + tried + " heliosphere crafting recipes tried, " + conflicts + " give something else");
        });
        dump(ctx, sp);
    }

    /** Machines pick the most specific recipe, furnaces feed the grid, loot by level, early sieges hold only evolved machines. */
    private void fixes(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 7200 140 7200");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 2;
            o[0] = x0; o[1] = g; o[2] = z0;
            var B = (java.util.function.Function<String, net.minecraft.world.level.block.state.BlockState>) id -> com.heliosphere.core.Reg.getBlock(id).defaultBlockState();
            for (int i = -2; i <= 8; i++) for (int j = -2; j <= 4; j++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            // the assembly station with the habitat emitter's inputs (it used to make nozzle bells of them)
            var asmPos = new net.minecraft.core.BlockPos(x0, g, z0);
            l.setBlock(asmPos, B.apply("assembly_station"), 3);
            var asm = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(asmPos);
            String[][] in = {{"steel_plate", "8"}, {"processor", "2"}, {"electric_motor", "2"}, {"circuit_board", "4"}, {"battery_cell", "4"}, {"canister_oxygen", "4"}};
            for (int k = 0; k < in.length; k++) asm.setItem(k, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get(in[k][0]), Integer.parseInt(in[k][1])));
            asm.setEnergy(asm.capacity());
            ((com.heliosphere.core.machine.Startable) asm).heliosphere$arm(true);   // its start button
            // a lit furnace, a cable and a battery bank
            var fur = new net.minecraft.core.BlockPos(x0 + 4, g, z0);
            l.setBlock(fur, net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState(), 3);
            var fbe = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) l.getBlockEntity(fur);
            fbe.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON, 16));
            fbe.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL, 8));
            l.setBlock(fur.east(), B.apply("cable"), 3);
            l.setBlock(fur.east(2), B.apply("cable"), 3);
            l.setBlock(fur.east(3), B.apply("battery_bank"), 3);
            l.setBlock(fur.south(2), net.minecraft.world.level.block.Blocks.BLAST_FURNACE.defaultBlockState(), 3);
            var bbe = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) l.getBlockEntity(fur.south(2));
            bbe.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON, 16));
            bbe.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL, 8));
            l.setBlock(fur.south(2).east(), B.apply("cable"), 3);
            l.setBlock(fur.south(2).east(2), B.apply("cable"), 3);
            l.setBlock(fur.south(2).east(3), B.apply("battery_bank"), 3);
            report.add("[info] furnace is a grid node: " + (fbe instanceof com.heliosphere.core.machine.EnergyNode) + ", cable connects: " + l.getBlockState(fur.east()));
            // loot by level: 200 draws each
            for (String id : new String[]{"patrol_drone", "security_walker", "siege_drone", "mortar_walker", "siege_walker", "rail_sentinel", "titan_walker", "strike_jet", "colossus"}) {
                java.util.Map<String, Integer> tally = new java.util.TreeMap<>();
                int stacks = 0;
                for (int k = 0; k < 200; k++) for (var st : com.heliosphere.hostiles.arsenal.TechLoot.roll(id, false, l.random)) {
                    stacks++;
                    tally.merge(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath(), st.getCount(), Integer::sum);
                }
                report.add("[info] loot " + id + " (level " + com.heliosphere.hostiles.arsenal.EnemyRoster.tier(id) + "): " + String.format("%.1f", stacks / 200.0) + " stacks a kill; " + tally);
            }
            // a real kill: a security walker destroyed by the player
            var mob = com.heliosphere.planets.tech.TechCombat.spawn(l, "security_walker", x0 + 2.5, g, z0 + 3.5, p);
            if (mob != null) {
                mob.setLastHurtByPlayer(p, 100);
                mob.hurtServer(l, l.damageSources().playerAttack(p), 100000);
            }
            // early sieges: what may come on day 10 and day 100 at difficulty 3 and 7
            for (long day : new long[]{10, 100, 200}) for (int d : new int[]{3, 7}) {
                var pool = new java.util.ArrayList<>(com.heliosphere.hostiles.arsenal.EnemyRoster.pool(d));
                pool.removeIf(id -> !com.heliosphere.hostiles.arsenal.EnemyRoster.unlocked(id, day));
                report.add("[info] siege pool day " + day + " difficulty " + d + ": " + pool);
            }
            report.add("[info] early stats: patrol " + role("patrol_drone") + ", assault " + role("assault_drone") + ", security " + role("security_walker") + ", swarm " + role("swarm_drone"));
        });
        ctx.waitTicks(40);
        server(sp, s -> {
            var l = s.overworld();
            var box = new net.minecraft.world.phys.AABB(o[0] - 4, o[1] - 4, o[2] - 4, o[0] + 8, o[1] + 6, o[2] + 10);
            java.util.List<String> drops = new java.util.ArrayList<>();
            for (var it : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box))
                drops.add(it.getItem().getCount() + "x" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath());
            report.add("[info] security walker killed by the player dropped " + drops);
            for (var it : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) it.discard();
        });
        for (int k = 0; k < 75; k++) {
            ctx.waitTicks(10);
            server(sp, s -> { var asm = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2])); asm.setEnergy(asm.capacity()); });
        }
        server(sp, s -> {
            var l = s.overworld();
            var asm = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2]));
            try {
                for (String fld : new String[]{"status", "progress", "maxProgress", "recipeIndex"}) {
                    var fd = com.heliosphere.core.machine.MachineBlockEntity.class.getDeclaredField(fld); fd.setAccessible(true);
                    report.add("[info] assembly station " + fld + " = " + fd.get(asm));
                }
            } catch (ReflectiveOperationException e) { report.add("[info] " + e); }
            report.add("[info] assembly capacity " + asm.capacity());
            try {
                var fd = com.heliosphere.core.machine.MachineBlockEntity.class.getDeclaredField("recipeIndex"); fd.setAccessible(true);
                int ri = (int) fd.get(asm);
                if (ri >= 0) report.add("[info] assembly running recipe makes " + asm.type().recipes().get(ri).outputs.get(0).stack());
            } catch (ReflectiveOperationException e) { report.add("[info] " + e); }
            StringBuilder outs = new StringBuilder();
            for (int k = 0; k < asm.getContainerSize(); k++) if (!asm.getItem(k).isEmpty())
                outs.append(k).append(':').append(asm.getItem(k).getCount()).append('x').append(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(asm.getItem(k).getItem()).getPath()).append(' ');
            report.add("[info] assembly station with the habitat emitter inputs after 20 s: " + outs);
            var fur = new net.minecraft.core.BlockPos(o[0] + 4, o[1], o[2]);
            report.add("[info] furnace heat: battery bank " + ((com.heliosphere.core.machine.EnergyNode) l.getBlockEntity(fur.east(3))).energy()
                    + " FE (furnace), " + ((com.heliosphere.core.machine.EnergyNode) l.getBlockEntity(fur.south(2).east(3))).energy() + " FE (blast furnace) after 22 s");
        });
        shot(ctx, "fixes");
    }

    private static String role(String id) {
        for (var r : com.heliosphere.planets.tech.TechCombat.ROLES) if (r.id().equals(id)) return r.hp() + "hp/" + r.damage() + "dmg/day" + r.day();
        return "?";
    }

    /** A player dies with a full inventory and respawns: the server's tick time and the client's frame rate around it. */
    private void death(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 7600 140 7600");
        ctx.waitTicks(80);
        cmd(sp, "gamemode survival @a");
        long[] mark = new long[1];
        server(sp, s -> {
            ServerPlayer p = player(s);
            String[] stuff = {"service_pistol", "battle_rifle", "rotary_cannon", "portable_sentry", "sam_wrench", "bio_capsule", "steel_plate", "circuit_board", "laoba_lunch"};
            for (int k = 0; k < 36; k++) {
                var it = com.heliosphere.core.Reg.get(stuff[k % stuff.length]);
                if (it != null) p.getInventory().setItem(k, new net.minecraft.world.item.ItemStack(it, Math.min(it.getDefaultMaxStackSize(), 1 + k)));
            }
            var chest = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE);
            com.heliosphere.planets.gear.ShoulderSentry.setMk(chest, 3);
            com.heliosphere.planets.gear.ShoulderSentry.setCharge(chest, 5000);
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, chest);
            report.add("[info] death: before " + ticks(s, 60));
        });
        int fps0 = fps(ctx);
        Thread[] serverThread = new Thread[1];
        server(sp, s -> serverThread[0] = Thread.currentThread());
        java.util.Map<String, Integer> prof = new java.util.concurrent.ConcurrentHashMap<>();
        boolean[] on = {true};
        Thread sampler = new Thread(() -> {
            while (on[0]) {
                StackTraceElement[] st = serverThread[0].getStackTrace();
                int depth = 0;
                for (StackTraceElement e : st) {
                    String c = e.getClassName();
                    if (c.startsWith("com.heliosphere") || (depth < 3 && !c.startsWith("java."))) prof.merge(c.substring(c.lastIndexOf('.') + 1) + "." + e.getMethodName(), 1, Integer::sum);
                    if (++depth > 40) break;
                }
                prof.merge("#samples", 1, Integer::sum);
                try { Thread.sleep(1); } catch (InterruptedException ex) { return; }
            }
        });
        sampler.setDaemon(true);
        sampler.start();
        cmd(sp, "kill @p");
        ctx.waitTicks(80);
        server(sp, s -> report.add("[info] death: 4 s after dying " + ticks(s, 80) + ", item entities " + s.overworld().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                player(s).getBoundingBox().inflate(16)).size() + ", siege/strike state ok"));
        int fps1 = fps(ctx);
        ctx.runOnClient(mc -> { if (mc.player != null) mc.player.respawn(); });
        ctx.waitTicks(100);
        on[0] = false;
        var top = new java.util.ArrayList<>(prof.entrySet());
        top.sort((a, b) -> b.getValue() - a.getValue());
        report.add("[info] death: server thread samples " + top.subList(0, Math.min(45, top.size())));
        server(sp, s -> report.add("[info] death: 5 s after respawning " + ticks(s, 100) + ", alive " + player(s).isAlive()));
        int fps2 = fps(ctx);
        report.add("[info] death: client fps before " + fps0 + ", dead " + fps1 + ", respawned " + fps2);
        cmd(sp, "gamemode creative @a");
    }

    private static String ticks(MinecraftServer s, int n) {
        long[] t = s.getTickTimesNanos();
        int idx = s.getTickCount();
        double max = 0, sum = 0;
        for (int k = 1; k <= n && k <= t.length; k++) {
            double ms = t[Math.floorMod(idx - k, t.length)] / 1e6;
            max = Math.max(max, ms); sum += ms;
        }
        return String.format("tick avg %.1f ms, max %.1f ms over %d ticks", sum / Math.min(n, t.length), max, Math.min(n, t.length));
    }

    private static int fps(ClientGameTestContext ctx) {
        return ctx.computeOnClient(mc -> mc.getFps());
    }

    /** Every turret kind, charged (not creative), against a zombie on the ground; flak also with a drone overhead; one fed by cable. */
    private void turrets(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 8000 140 8000");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            o[0] = x0; o[1] = g; o[2] = z0;
            var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
            for (int i = -4; i <= 76; i++) for (int j = -4; j <= 16; j++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), stone, 2);
                for (int h = 0; h < 6; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            int i = 0;
            for (var k : com.heliosphere.planets.defense.mk.TurretKind.values()) {
                var pos = new net.minecraft.core.BlockPos(x0 + i * 10, g, z0);
                l.setBlock(pos, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(k).defaultBlockState(), 3);
                var be = (com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(pos);
                if (k != com.heliosphere.planets.defense.mk.TurretKind.LASER) be.setEnergy(be.capacity());
                var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                z.snapTo(x0 + i * 10 + 0.5, g, z0 + 9.5, 0, 0);
                z.setNoAi(true);
                z.setPersistenceRequired();
                l.addFreshEntity(z);
                i++;
            }
            // the laser turret is fed through ten blocks of cable from a charged battery bank
            for (int c = 1; c <= 10; c++) l.setBlock(new net.minecraft.core.BlockPos(x0, g, z0 - c), com.heliosphere.core.Reg.getBlock("cable").defaultBlockState(), 3);
            var bank = new net.minecraft.core.BlockPos(x0, g, z0 - 11);
            l.setBlock(bank, com.heliosphere.core.Reg.getBlock("battery_bank").defaultBlockState(), 3);
            ((com.heliosphere.core.machine.EnergyNode) l.getBlockEntity(bank)).setEnergy(((com.heliosphere.core.machine.EnergyNode) l.getBlockEntity(bank)).capacity());
            // a drone over the flak turret
            int fx = x0 + 30;
            var drone = com.heliosphere.planets.tech.TechCombat.spawn(l, "patrol_drone", fx + 0.5, g + 14, z0 - 6.5, p);
            if (drone instanceof net.minecraft.world.entity.Mob m) { m.setNoAi(true); m.setNoGravity(true); }
        });
        ctx.waitTicks(100);
        server(sp, s -> {
            var l = s.overworld();
            int i = 0;
            for (var k : com.heliosphere.planets.defense.mk.TurretKind.values()) {
                var pos = new net.minecraft.core.BlockPos(o[0] + i * 10, o[1], o[2]);
                var be = (com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(pos);
                var zs = l.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Zombie.class, new net.minecraft.world.phys.AABB(pos).inflate(3, 3, 12));
                String zh = zs.isEmpty() ? "dead" : String.format("%.0f", zs.getFirst().getHealth());
                report.add("[info] turret " + k.id + ": energy " + be.energy() + "/" + be.capacity() + ", zombie " + zh + (k == com.heliosphere.planets.defense.mk.TurretKind.FLAK
                        ? ", drone " + l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, new net.minecraft.world.phys.AABB(pos).inflate(20)).stream().map(m -> String.format("%.0f", m.getHealth())).toList() : ""));
                i++;
            }
        });
        // flak against the ground alone
        server(sp, s -> {
            var l = s.overworld();
            var pos = new net.minecraft.core.BlockPos(o[0] + 30, o[1], o[2]);
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, new net.minecraft.world.phys.AABB(pos).inflate(30))) m.discard();
            var z = net.minecraft.world.entity.EntityType.HUSK.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            z.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 12.5, 0, 0);
            z.setNoAi(true); z.setPersistenceRequired();
            l.addFreshEntity(z);
        });
        ctx.waitTicks(80);
        server(sp, s -> {
            var l = s.overworld();
            var pos = new net.minecraft.core.BlockPos(o[0] + 30, o[1], o[2]);
            var hs = l.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Husk.class, new net.minecraft.world.phys.AABB(pos).inflate(4, 4, 16));
            report.add("[info] flak against a ground husk: " + (hs.isEmpty() ? "dead" : String.format("health %.0f", hs.getFirst().getHealth())));
        });
        look(ctx, 0, 10);
        shot(ctx, "turrets");
        cmd(sp, "gamemode creative @a");
    }

    /** The assembly station waits for its start button: half the inputs in, nothing happens; all in, still nothing; press start, it makes it. */
    private void startButton(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 8400 140 8400");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            var pos = p.blockPosition().offset(2, 0, 0);
            o[0] = pos.getX(); o[1] = pos.getY(); o[2] = pos.getZ();
            l.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            l.setBlock(pos, com.heliosphere.core.Reg.getBlock("assembly_station").defaultBlockState(), 3);
            var asm = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(pos);
            asm.setEnergy(asm.capacity());
            asm.setItem(0, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("steel_plate"), 8));   // a nozzle bell's worth, and more
            p.openMenu(asm);
        });
        ctx.waitTicks(60);
        server(sp, s -> {
            var asm = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2]));
            report.add("[info] start button: 8 steel plates in for 3 s, not started: slot 0 " + asm.getItem(0).getCount() + ", output " + asm.getItem(9));
            String[][] in = {{"processor", "2"}, {"electric_motor", "2"}, {"circuit_board", "4"}, {"battery_cell", "4"}, {"canister_oxygen", "4"}};
            for (int k = 0; k < in.length; k++) asm.setItem(k + 1, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get(in[k][0]), Integer.parseInt(in[k][1])));
        });
        ctx.waitTicks(20);
        shot(ctx, "start_button");
        ctx.runOnClient(mc -> {
            if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> cs)
                mc.gameMode.handleInventoryButtonClick(cs.getMenu().containerId, 0);
            report.add("[info] start button pressed on " + (mc.screen == null ? "no screen" : mc.screen.getClass().getSimpleName()));
        });
        for (int k = 0; k < 75; k++) {
            ctx.waitTicks(10);
            server(sp, s -> { var asm = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2])); asm.setEnergy(asm.capacity()); });
        }
        server(sp, s -> {
            var asm = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2]));
            report.add("[info] start button: after pressing, output " + asm.getItem(9) + ", still armed " + ((com.heliosphere.core.machine.Startable) asm).heliosphere$armed()
                    + ", steel left " + asm.getItem(0).getCount());
        });
        ctx.runOnClient(mc -> mc.setScreen(null));
    }

    /** Every turret at Mk 0 to V side by side, for the look of the upgrades. */
    private void turretMk(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 8800 140 8800");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            o[0] = x0; o[1] = g; o[2] = z0;
            for (int i = -3; i <= 16; i++) for (int j = -3; j <= 16; j++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int h = 0; h < 8; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            var kinds = com.heliosphere.planets.defense.mk.TurretKind.values();
            for (int r = 0; r < kinds.length; r++) for (int mk = 0; mk <= 5; mk++) {
                var pos = new net.minecraft.core.BlockPos(x0 + mk * 2, g, z0 + r * 2);
                l.setBlock(pos, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(kinds[r]).defaultBlockState(), 3);
                var be = (com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(pos);
                be.adopt(0, mk, null);
            }
            p.teleportTo(x0 + 5, g + 5.5, z0 - 4.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        ctx.waitTicks(40);
        look(ctx, 20, 38);
        ctx.waitTicks(20);
        shot(ctx, "turret_mk_all");
        server(sp, s -> { ServerPlayer p = player(s); p.teleportTo(o[0] + 5.5, o[1] + 1.6, o[2] - 2.2); });
        ctx.waitTicks(20);
        look(ctx, 0, 18);
        ctx.waitTicks(20);
        shot(ctx, "turret_mk_laser");
        server(sp, s -> { ServerPlayer p = player(s); p.teleportTo(o[0] + 5.5, o[1] + 1.6, o[2] + 6.0 - 2.2); });
        ctx.waitTicks(20);
        look(ctx, 0, 18);
        ctx.waitTicks(20);
        shot(ctx, "turret_mk_flak");
    }

    /** Titanium plates from the CNC machine stack (in its output slot and in the inventory); an old plate with a tolerance is cleared. */
    private void stack(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            var pos = p.blockPosition().offset(2, 0, 0);
            o[0] = pos.getX(); o[1] = pos.getY(); o[2] = pos.getZ();
            l.setBlock(pos, com.heliosphere.core.Reg.getBlock("cnc_machine").defaultBlockState(), 3);
            var cnc = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(pos);
            cnc.setItem(0, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("ti64_ingot"), 12));
            var old = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("ti64_plate"), 3);
            old.set(com.heliosphere.core.env.HelioComponents.QUALITY, new com.heliosphere.core.env.HelioComponents.Quality(0.83f, false));
            p.getInventory().setItem(5, old);
            p.getInventory().setItem(6, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("ti64_plate"), 2));
        });
        for (int k = 0; k < 60; k++) {
            ctx.waitTicks(10);
            server(sp, s -> { var m = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2])); m.setEnergy(m.capacity()); });
        }
        server(sp, s -> {
            ServerPlayer p = player(s);
            var cnc = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2]));
            StringBuilder b = new StringBuilder();
            for (int k = 0; k < cnc.getContainerSize(); k++) if (!cnc.getItem(k).isEmpty())
                b.append(k).append(':').append(cnc.getItem(k).getCount()).append('x').append(cnc.getItem(k).getItem()).append(cnc.getItem(k).getComponentsPatch().isEmpty() ? "" : " " + cnc.getItem(k).getComponentsPatch()).append("  ");
            report.add("[info] cnc after 30 s with 12 titanium ingots: " + b);
            var a = p.getInventory().getItem(5); var c = p.getInventory().getItem(6);
            report.add("[info] old plate cleared: " + !a.has(com.heliosphere.core.env.HelioComponents.QUALITY) + ", stacks with a plain plate: "
                    + net.minecraft.world.item.ItemStack.isSameItemSameComponents(a, c));
        });
        cmd(sp, "gamemode creative @a");
    }

    /** The shoulder sentry firing, seen from behind and from the side; what it hits, and the hostiles round it, glow. */
    private void shoulderFx(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 9200 140 9200");
        ctx.waitTicks(60);
        cmd(sp, "time set 13000");
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            o[0] = x0; o[1] = g; o[2] = z0;
            for (int i = -6; i <= 6; i++) for (int j = -4; j <= 20; j++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                for (int h = 0; h < 6; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            p.setYRot(0); p.setYBodyRot(0); p.setYHeadRot(0);
            var chest = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_CHESTPLATE);
            com.heliosphere.planets.gear.ShoulderSentry.setMk(chest, 3);
            com.heliosphere.planets.gear.ShoulderSentry.setCharge(chest, 18000);
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, chest);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 2000, 4));
            for (int k = 0; k < 5; k++) {
                var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                z.snapTo(x0 + 0.5 + (k - 2) * 1.6, g, z0 + 12.5 + (k % 2), 180, 0);
                z.setNoAi(true); z.setPersistenceRequired();
                z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400); z.setHealth(400);
                l.addFreshEntity(z);
            }
        });
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
        look(ctx, 0, 8);
        ctx.waitTicks(30);
        int shots0 = com.heliosphere.planets.gear.ShoulderSentry.shots;
        for (int k = 0; k < 40 && com.heliosphere.planets.gear.ShoulderSentry.shots == shots0; k++) ctx.waitTicks(1);
        ctx.waitTicks(1);
        shot(ctx, "shoulder_fire_back");
        ctx.waitTicks(20);
        server(sp, s -> {
            var l = s.overworld();
            var zs = l.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Zombie.class, new net.minecraft.world.phys.AABB(o[0] - 8, o[1] - 2, o[2], o[0] + 8, o[1] + 4, o[2] + 20));
            report.add("[info] shoulder sentry: shots " + (com.heliosphere.planets.gear.ShoulderSentry.shots - shots0) + ", zombies glowing "
                    + zs.stream().filter(z -> z.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING)).count() + "/" + zs.size()
                    + ", health " + zs.stream().map(z -> String.format("%.0f", z.getHealth())).toList());
        });
        cmd(sp, "time set 6000");
        ctx.runOnClient(mc -> { mc.gui.getChat().clearMessages(false); mc.options.hideGui = true; mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); });
        look(ctx, 0, 0);
        ctx.runOnClient(mc -> { if (mc.player != null) { mc.player.setYRot(-55); mc.player.setYBodyRot(-55); } });
        ctx.waitTicks(10);
        shot(ctx, "shoulder_model_mk3");
        server(sp, s -> {
            var chest = player(s).getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            com.heliosphere.planets.gear.ShoulderSentry.setMk(chest, 5);
        });
        ctx.waitTicks(10);
        shot(ctx, "shoulder_model_mk5");
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
        look(ctx, 30, 10);
        ctx.waitTicks(10);
        shot(ctx, "shoulder_model_mk5_back");
        int s1 = com.heliosphere.planets.gear.ShoulderSentry.shots;
        for (int k = 0; k < 40 && com.heliosphere.planets.gear.ShoulderSentry.shots == s1; k++) ctx.waitTicks(1);
        ctx.waitTicks(1);
        shot(ctx, "shoulder_fire_front");
        ctx.runOnClient(mc -> { mc.options.hideGui = false; mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); });
        cmd(sp, "time set 6000");
        cmd(sp, "gamemode creative @a");
    }

    /** The sentry survives its chestplate breaking; it can be worn bare; the acid cloth lets the sun through to a solar panel. */
    private void gear2(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 9600 140 9600");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            p.getInventory().clearContent();
            var chest = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE);
            com.heliosphere.planets.gear.ShoulderSentry.setMk(chest, 2);
            com.heliosphere.planets.gear.ShoulderSentry.setCharge(chest, 7777);
            chest.setDamageValue(chest.getMaxDamage() - 1);
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, chest);
            chest.hurtAndBreak(3, l, p, it -> {});
            var back = net.minecraft.world.item.ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).getItem() == com.heliosphere.planets.defense.mk.Sentries.PORTABLE_ITEM) back = p.getInventory().getItem(i);
            report.add("[info] chestplate broke: chest now " + p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST) + ", sentry back in inventory " + !back.isEmpty()
                    + (back.isEmpty() ? "" : ", Mk " + com.heliosphere.planets.defense.mk.PortableSentryItem.mk(back) + ", " + com.heliosphere.planets.defense.mk.PortableSentryItem.energy(back) + " FE"));
            // worn bare: right-click with it
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, back.copy());
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (i != p.getInventory().getSelectedSlot() && p.getInventory().getItem(i).getItem() == com.heliosphere.planets.defense.mk.Sentries.PORTABLE_ITEM) p.getInventory().setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
            var r = p.gameMode.useItem(p, l, p.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND);
            var worn = p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            report.add("[info] bare sentry: use " + r + ", chest slot " + worn + ", charge " + com.heliosphere.planets.gear.ShoulderSentry.charge(worn) + ", Mk " + com.heliosphere.planets.gear.ShoulderSentry.mk(worn));
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            o[0] = x0; o[1] = g; o[2] = z0;
            for (int i = -6; i <= 6; i++) for (int j = -6; j <= 14; j++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                for (int h = 0; h < 8; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            z.snapTo(x0 + 0.5, g, z0 + 8.5, 180, 0);
            z.setNoAi(true); z.setPersistenceRequired();
            l.addFreshEntity(z);
            // a solar panel under a roof of acid cloth, and one under a roof of stone
            var cloth = com.heliosphere.core.Reg.getBlock("acid_roof_cloth").defaultBlockState();
            for (int i = -5; i <= -1; i++) for (int j = -5; j <= -1; j++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + 4, z0 + j), cloth, 3);
            l.setBlock(new net.minecraft.core.BlockPos(x0 - 3, g, z0 - 3), com.heliosphere.core.Reg.getBlock("solar_panel").defaultBlockState(), 3);
            l.setBlock(new net.minecraft.core.BlockPos(x0 + 3, g + 4, z0 - 3), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            l.setBlock(new net.minecraft.core.BlockPos(x0 + 3, g, z0 - 3), com.heliosphere.core.Reg.getBlock("solar_panel").defaultBlockState(), 3);
        });
        int s0 = com.heliosphere.planets.gear.ShoulderSentry.shots;
        ctx.waitTicks(200);
        server(sp, s -> {
            var l = s.overworld();
            int x0 = o[0], g = o[1], z0 = o[2];
            report.add("[info] bare sentry shots in 10 s: " + (com.heliosphere.planets.gear.ShoulderSentry.shots - s0));
            var under = new net.minecraft.core.BlockPos(x0 - 3, g + 1, z0 - 3);
            var clothState = l.getBlockState(new net.minecraft.core.BlockPos(x0 - 3, g + 4, z0 - 3));
            report.add("[info] acid cloth: " + clothState.getBlock().getClass().getSimpleName() + ", sky light under it " + l.getBrightness(net.minecraft.world.level.LightLayer.SKY, under)
                    + ", canSeeSky " + l.canSeeSky(under) + ", rain cover (surface height " + l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x0 - 3, z0 - 3) + " > " + (g + 1) + ")");
            report.add("[info] solar under cloth " + ((com.heliosphere.core.machine.EnergyNode) l.getBlockEntity(new net.minecraft.core.BlockPos(x0 - 3, g, z0 - 3))).energy()
                    + " FE, under stone " + ((com.heliosphere.core.machine.EnergyNode) l.getBlockEntity(new net.minecraft.core.BlockPos(x0 + 3, g, z0 - 3))).energy() + " FE");
            report.add("[info] early machines: patrol " + role("patrol_drone") + ", assault " + role("assault_drone") + ", security " + role("security_walker") + ", mortar " + role("mortar_walker"));
            ServerPlayer p = player(s);
            p.teleportTo(x0 - 3.5, g, z0 + 1.5);
        });
        ctx.runOnClient(mc -> { mc.gui.getChat().clearMessages(false); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); });
        look(ctx, 180, -35);
        ctx.waitTicks(30);
        shot(ctx, "gear2_cloth_bare_sentry");
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        cmd(sp, "gamemode creative @a");
    }

    /** Picking up an energy weapon alarms the machines: a warning, then a large counter-attack where the player stands. */
    private void alarm(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 10000 140 10000");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            s.overworld().setDayTime(130L * 24000 + 6000);                     // day 130, stage 6
            StringBuilder gaps = new StringBuilder();
            for (int st : new int[]{1, 4, 8, 12, 15}) gaps.append(" stage ").append(st).append(": ").append(String.format("%.2f", com.heliosphere.hostiles.arsenal.Evolution.siegeGap(st, false) / 24000.0)).append(" d");
            report.add("[info] siege gaps:" + gaps + "; no sieges before day " + com.heliosphere.hostiles.siege.Sieges.GRACE_DAYS);
            ServerPlayer p = player(s);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 6000, 4));
            p.getInventory().add(new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("laser_rifle")));
        });
        ctx.waitTicks(220);
        server(sp, s -> {
            ServerPlayer p = player(s);
            report.add("[info] alarm after holding a laser rifle: " + com.heliosphere.hostiles.siege.Sieges.alarmState(p));
            com.heliosphere.hostiles.siege.Sieges.alarmNow(p, s.overworld().getGameTime() + 20);
        });
        ctx.waitTicks(220);
        server(sp, s -> report.add("[info] counter-attacks under way: " + com.heliosphere.hostiles.siege.Sieges.bigSieges()));
        ctx.waitTicks(700);
        server(sp, s -> {
            report.add("[info] counter-attack after the first wave: " + com.heliosphere.hostiles.siege.Sieges.bigSieges());
            ServerPlayer p = player(s);
            var mobs = s.overworld().getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(80));
            java.util.Map<String, Integer> kinds = new java.util.TreeMap<>();
            for (var m : mobs) kinds.merge(m.role() == null ? "?" : m.role().id(), 1, Integer::sum);
            report.add("[info] machines round the player: " + kinds);
        });
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        shot(ctx, "alarm_counter_attack");
        server(sp, s -> { for (var m : s.overworld().getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, player(s).getBoundingBox().inflate(120))) m.discard(); });
        cmd(sp, "gamemode creative @a");
    }

    /** A difficulty 12 fortress' nuclear silo: fuelling warnings, the launch, and a Buk battery shooting the missile down. */
    private void silo(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 11000 140 11000");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            var l = s.overworld();
            l.setDayTime(312L * 24000 + 6000);
            ServerPlayer p = player(s);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 12000, 4));
            o[0] = p.getBlockX(); o[1] = p.getBlockY(); o[2] = p.getBlockZ();
            // health past 1024 now holds
            var colossus = com.heliosphere.planets.tech.TechCombat.spawn(l, "colossus", p.getX() + 40, p.getY(), p.getZ(), null);
            var titan = com.heliosphere.planets.tech.TechCombat.spawn(l, "titan_walker", p.getX() + 30, p.getY(), p.getZ(), null);
            var overseer = com.heliosphere.planets.tech.TechCombat.spawn(l, "fortress_overseer", p.getX() + 50, p.getY(), p.getZ(), null);
            report.add("[info] health: colossus " + (colossus == null ? "-" : colossus.getMaxHealth()) + ", overseer " + (overseer == null ? "-" : overseer.getMaxHealth())
                    + ", titan " + (titan == null ? "-" : titan.getMaxHealth()));
            for (var m : new net.minecraft.world.entity.Entity[]{colossus, titan, overseer}) if (m != null) m.discard();
            // a silo fortress 600 blocks east, with its countdown nearly run; a Buk battery by the player
            com.heliosphere.hostiles.fortress.Fortresses.testSilo(l, p.getBlockX() + 600, p.getBlockZ(), 12, 300);
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o[0], o[2]);
            for (int dx = -14; dx <= 14; dx++) for (int dz = -14; dz <= 14; dz++) for (int dy = 0; dy < 25; dy++)
                l.setBlock(new net.minecraft.core.BlockPos(o[0] + dx, g + dy, o[2] + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, new net.minecraft.core.BlockPos(o[0] - 6, g, o[2]), p, null);
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, new net.minecraft.core.BlockPos(o[0] + 6, g, o[2]), p, null);
            var bat = new net.minecraft.core.BlockPos(o[0], g, o[2] + 6);
            l.setBlock(bat, com.heliosphere.planets.defense.sam.SamSites.BATTERY.defaultBlockState(), 3);
            com.heliosphere.planets.defense.sam.SamSites.BATTERY.setPlacedBy(l, bat, l.getBlockState(bat), p, new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.sam.SamSites.BATTERY));
            p.teleportTo(o[0] + 0.5, g + 4, o[2] + 12.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        ctx.waitTicks(380);
        server(sp, s -> report.add("[info] silo: launched " + com.heliosphere.hostiles.fortress.Fortresses.siloLaunches() + ", machine nukes in the air "
                + s.overworld().getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, player(s).getBoundingBox().inflate(400), m -> m.spec() == com.heliosphere.planets.defense.sam.MissileSpec.ICBM).size()));
        look(ctx, -90, -25);
        shot(ctx, "silo_launch");
        for (int k = 0; k < 40 && com.heliosphere.planets.defense.sam.GuidedMissile.icbmsShotDown == 0; k++) {
            ctx.waitTicks(10);
            if (k % 2 == 0) server(sp, s -> {
                var l = s.overworld();
                StringBuilder b = new StringBuilder("[info] t" + l.getGameTime() % 100000 + ":");
                for (var m : l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, player(s).getBoundingBox().inflate(900)))
                    b.append(' ').append(m.spec()).append(String.format("@%.0f,%.0f,%.0f", m.getX() - o[0], m.getY(), m.getZ() - o[2]));
                for (var v : l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.SamVehicle.class, player(s).getBoundingBox().inflate(40)))
                    b.append(" | ").append(v.kind()).append(" ammo ").append(v.ammo()).append(" E ").append(v.energy());
                report.add(b.toString());
            });
        }
        server(sp, s -> report.add("[info] icbm trace:" + com.heliosphere.planets.defense.sam.GuidedMissile.ICBM_TRACE));
        server(sp, s -> report.add("[info] silo: machine nukes shot down " + com.heliosphere.planets.defense.sam.GuidedMissile.icbmsShotDown + ", still flying "
                + s.overworld().getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, player(s).getBoundingBox().inflate(600), m -> m.spec() == com.heliosphere.planets.defense.sam.MissileSpec.ICBM).size()));
        shot(ctx, "silo_after");
        cmd(sp, "gamemode creative @a");
    }

    /** Every turret firing, seen from behind them by day. */
    private void turretFx(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 11400 140 11400");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            l.setDayTime(6000);
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            o[0] = x0; o[1] = g; o[2] = z0;
            for (int i = -10; i <= 26; i++) for (int j = -6; j <= 30; j++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int h = 0; h < 10; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            int i = 0;
            for (var k : com.heliosphere.planets.defense.mk.TurretKind.values()) {
                var pos = new net.minecraft.core.BlockPos(x0 + i * 3 - 2, g, z0 + 4);
                l.setBlock(pos, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(k).defaultBlockState(), 3);
                ((com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(pos)).creative(true);
                for (int n = 0; n < 2; n++) {
                    var z = net.minecraft.world.entity.EntityType.HUSK.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    z.snapTo(x0 + i * 3 - 2 + 0.5 + n, g + (k == com.heliosphere.planets.defense.mk.TurretKind.FLAK ? 6 : 0), z0 + 20.5, 180, 0);
                    z.setNoAi(true); z.setNoGravity(k == com.heliosphere.planets.defense.mk.TurretKind.FLAK); z.setPersistenceRequired();
                    z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000); z.setHealth(2000);
                    l.addFreshEntity(z);
                }
                i++;
            }
            p.teleportTo(x0 + 8.5, g + 3, z0 - 3.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        ctx.runOnClient(mc -> mc.gui.getChat().clearMessages(false));
        look(ctx, 0, 12);
        ctx.waitTicks(60);
        for (int k = 0; k < 3; k++) { ctx.waitTicks(3); shot(ctx, "turret_fx_" + k); }
        server(sp, s -> { for (var z : s.overworld().getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Husk.class, player(s).getBoundingBox().inflate(60))) z.discard(); });
    }

    /** The jetpack climbs on jump and flies down on sneak; a portable sentry clipped onto it fires. */
    private void jet2(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        double[] y = new double[4];
        cmd(sp, "execute in minecraft:overworld run tp @p 11800 140 11800");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            l.setDayTime(6000);
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            for (int i = -8; i <= 8; i++) for (int j = -8; j <= 16; j++) for (int h = 0; h < 40; h++)
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            var pack = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("jetpack"));
            com.heliosphere.planets.gear.JetpackItem.setFuel(pack, com.heliosphere.planets.gear.JetpackItem.TANK);
            boolean fits = com.heliosphere.planets.gear.ShoulderSentry.fits(pack);
            com.heliosphere.planets.gear.ShoulderSentry.setMk(pack, 3);
            com.heliosphere.planets.gear.ShoulderSentry.setCharge(pack, 15000);
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, pack);
            report.add("[info] sentry fits the jetpack: " + fits + ", charge on it " + com.heliosphere.planets.gear.ShoulderSentry.charge(pack) + ", fuel " + com.heliosphere.planets.gear.JetpackItem.fuel(pack));
            var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            z.snapTo(x0 + 0.5, g, z0 + 10.5, 180, 0);
            z.setNoAi(true); z.setPersistenceRequired();
            l.addFreshEntity(z);
            y[0] = p.getY();
        });
        int shots0 = com.heliosphere.planets.gear.ShoulderSentry.shots;
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(true));
        ctx.waitTicks(3);
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(false));
        ctx.waitTicks(2);
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(true));
        ctx.waitTicks(40);
        server(sp, s -> y[1] = player(s).getY());
        ctx.runOnClient(mc -> { mc.options.keyJump.setDown(false); mc.options.keyShift.setDown(true); });
        ctx.waitTicks(20);
        server(sp, s -> y[2] = player(s).getY());
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
        shot(ctx, "jet2_descending");
        ctx.waitTicks(40);
        ctx.runOnClient(mc -> { mc.options.keyShift.setDown(false); mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); });
        server(sp, s -> {
            ServerPlayer p = player(s);
            y[3] = p.getY();
            report.add(String.format("[info] jetpack: ground %.1f, after 2 s of jump %.1f (%.1f b/s), after 1 s of sneak %.1f (%.1f b/s), landed %.1f, health %.1f, sentry shots %d",
                    y[0], y[1], (y[1] - y[0]) / 2, y[2], (y[2] - y[1]), y[3], p.getHealth(), com.heliosphere.planets.gear.ShoulderSentry.shots - shots0));
        });
        cmd(sp, "gamemode creative @a");
    }

    /** Flak against artillery: a mortar walker shells a spot guarded by a flak turret; and a turret on a pillar fires down at its foot. */
    private void flakShells(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 12600 140 12600");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            l.setDayTime(150L * 24000 + 6000);
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            o[0] = x0; o[1] = g; o[2] = z0;
            for (int i = -12; i <= 12; i++) for (int j = -6; j <= 60; j++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                for (int h = 0; h < 12; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            // the flak turret and a husk it guards (the mortar's target), the mortar walker 45 blocks away
            var flak = new net.minecraft.core.BlockPos(x0, g, z0);
            l.setBlock(flak, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(com.heliosphere.planets.defense.mk.TurretKind.FLAK).defaultBlockState(), 3);
            ((com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(flak)).creative(true);
            var mortar = com.heliosphere.planets.tech.TechCombat.spawn(l, "mortar_walker", x0 + 0.5, g, z0 + 48.5, p);
            if (mortar != null) { mortar.setPersistenceRequired(); mortar.setInvulnerable(true); }
            // a laser turret on a 6-block pillar, a husk right at its foot
            for (int h = 0; h < 6; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 - 8, g + h, z0), net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 3);
            var top = new net.minecraft.core.BlockPos(x0 - 8, g + 6, z0);
            l.setBlock(top, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(com.heliosphere.planets.defense.mk.TurretKind.LASER).defaultBlockState(), 3);
            ((com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(top)).creative(true);
            var h = net.minecraft.world.entity.EntityType.HUSK.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            h.snapTo(x0 - 6.5, g, z0 + 0.5, 0, 0);
            h.setNoAi(true); h.setPersistenceRequired();
            l.addFreshEntity(h);
            p.teleportTo(x0 + 6.5, g + 4, z0 - 6.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 4000, 4));
            if (mortar instanceof net.minecraft.world.entity.Mob m) m.setTarget(p);
        });
        ctx.runOnClient(mc -> mc.gui.getChat().clearMessages(false));
        look(ctx, 20, 15);
        int down0 = com.heliosphere.planets.defense.mk.Incoming.shotDown;
        for (int k = 0; k < 10; k++) {                                      // ten mortar rounds and ten siege shells at the turret's ground
            server(sp, s -> {
                var l = s.overworld();
                var from = new net.minecraft.world.phys.Vec3(o[0] + 0.5, o[1] + 2, o[2] + 48.5);
                var land = new net.minecraft.world.phys.Vec3(o[0] + 3.5 + l.random.nextGaussian(), o[1], o[2] + 4.5 + l.random.nextGaussian());
                com.heliosphere.planets.weapon.fx.CombatVfx.send(l, com.heliosphere.planets.weapon.fx.CombatVfx.MORTAR, 50, from, land, 1f);
                com.heliosphere.planets.defense.mk.Incoming.mortar(l, from, land, 50);
                var dir = land.add(0, 14, 0).subtract(from).normalize();
                var owners = l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, player(s).getBoundingBox().inflate(90));
                if (!owners.isEmpty()) com.heliosphere.planets.tech.TechProjectile.launch(l, owners.getFirst(), player(s), from.add(0, 2, 0), dir, 2, 12f);
            });
            ctx.waitTicks(30);
        }
        ctx.waitTicks(60);
        shot(ctx, "flak_shells");
        server(sp, s -> report.add("[info] flak: of 10 mortar rounds and 10 siege shells, shot down " + (com.heliosphere.planets.defense.mk.Incoming.shotDown - down0)));
        server(sp, s -> {
            var l = s.overworld();
            var hs = l.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Husk.class, new net.minecraft.world.phys.AABB(o[0] - 10, o[1] - 2, o[2] - 3, o[0] - 4, o[1] + 4, o[2] + 3));
            var mw = l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, player(s).getBoundingBox().inflate(90));
            report.add("[info] flak: mortar rounds fired " + com.heliosphere.planets.defense.mk.Incoming.fired + ", walkers " + mw.size()
                    + (mw.isEmpty() ? "" : ", target " + mw.getFirst().getTarget() + ", dist " + (int) mw.getFirst().distanceTo(player(s))));
            report.add("[info] flak: artillery rounds shot down " + com.heliosphere.planets.defense.mk.Incoming.shotDown + "; pillar turret's husk at its foot " + (hs.isEmpty() ? "dead" : "alive"));
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, player(s).getBoundingBox().inflate(80))) m.discard();
            player(s).setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        });
    }

    /** Do the machines attack? A survival player (1000 health) on open ground, machines 40 blocks away: shots, hits and behaviour over 30 s. */
    private static final java.util.Map<java.util.UUID, int[]> AGGRO = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile boolean aggroOn;
    private static boolean aggroHooked;

    private void aggro(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        java.util.List<java.util.UUID> ids = new java.util.ArrayList<>();
        cmd(sp, "execute in minecraft:overworld run tp @p 13000 140 13000");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            l.setDayTime(200L * 24000 + 6000);
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            for (int i = -30; i <= 30; i++) for (int j = -10; j <= 60; j++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                for (int h = 0; h < 14; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
            p.setHealth(1000);
            String[] kinds = {"security_walker", "mortar_walker", "siege_walker", "assault_drone", "arc_hound", "flame_walker", "titan_walker", "stalker", "siege_drone", "rail_sentinel"};
            for (int k = 0; k < kinds.length; k++) {
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, kinds[k], x0 - 27 + k * 6 + 0.5, g + (kinds[k].contains("drone") ? 8 : 0), z0 + 40.5, p);
                if (m != null) { m.setPersistenceRequired(); ids.add(m.getUUID()); AGGRO.put(m.getUUID(), new int[6]); }
            }
            if (!aggroHooked) {
                aggroHooked = true;
                net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(srv -> {
                    if (!aggroOn) return;
                    try {
                        var cdf = com.heliosphere.planets.tech.TechMob.class.getDeclaredField("cooldown"); cdf.setAccessible(true);
                        for (var e : AGGRO.entrySet()) {
                            if (!(srv.overworld().getEntity(e.getKey()) instanceof com.heliosphere.planets.tech.TechMob m)) continue;
                            int[] a = e.getValue();
                            int cd = cdf.getInt(m);
                            a[0]++;                                         // ticks alive
                            if (cd > a[5]) a[1]++;                          // cooldown went up: an attack
                            a[5] = cd;
                            var t = m.getTarget();
                            if (t != null) { a[2]++; if (m.hasLineOfSight(t)) a[3]++; if (m.distanceTo(t) <= m.role().range()) a[4]++; }
                        }
                    } catch (ReflectiveOperationException ex) { }
                });
            }
            aggroOn = true;
        });
        float[] health = new float[1];
        ctx.waitTicks(600);
        server(sp, s -> {
            aggroOn = false;
            ServerPlayer p = player(s);
            var l = s.overworld();
            report.add("[info] aggro: player health 1000 -> " + (int) p.getHealth() + " after 30 s, alive " + p.isAlive());
            for (var id : ids) {
                int[] a = AGGRO.get(id);
                var e = l.getEntity(id);
                String name = e instanceof com.heliosphere.planets.tech.TechMob m ? m.role().id() + String.format(" d%.0f/r%.0f", m.distanceTo(p), m.role().range()) : "(gone)";
                report.add("[info] aggro " + name + ": ticks " + a[0] + ", attacks " + a[1] + ", with target " + a[2] + ", in sight " + a[3] + ", in range " + a[4]);
            }
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(120))) m.discard();
            p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20);
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        });
    }

    /** The machines press: noticing from 110 blocks, closing in on a walled-in player, shooting turrets, and an airborne raid. */
    private void aggro2(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        java.util.UUID[] far = new java.util.UUID[2];
        cmd(sp, "execute in minecraft:overworld run tp @p 13600 140 13600");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            l.setDayTime(200L * 24000 + 6000);
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 1;
            o[0] = x0; o[1] = g; o[2] = z0;
            for (int i = -20; i <= 20; i++) for (int j = -10; j <= 120; j++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0 + j), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                for (int h = 0; h < 12; h++) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            // the player walled in: a 3x3 room of stone bricks with a roof
            for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) for (int h = 0; h <= 3; h++)
                if (Math.abs(i) == 2 || Math.abs(j) == 2 || h == 3) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g + h, z0 + j), net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 3);
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(5000);
            p.setHealth(5000);
            var a = com.heliosphere.planets.tech.TechCombat.spawn(l, "security_walker", x0 + 0.5, g, z0 + 78.5, null);   // far: must notice
            var b = com.heliosphere.planets.tech.TechCombat.spawn(l, "security_walker", x0 + 6.5, g, z0 + 18.5, null);    // inside its firing distance, no sight
            if (a != null) { a.setPersistenceRequired(); far[0] = a.getUUID(); }
            if (b != null) { b.setPersistenceRequired(); far[1] = b.getUUID(); }
        });
        ctx.waitTicks(300);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            var a = far[0] == null ? null : l.getEntity(far[0]);
            var b = far[1] == null ? null : l.getEntity(far[1]);
            report.add("[info] notice: walker spawned 78 blocks away, 15 s later " + (a instanceof com.heliosphere.planets.tech.TechMob m ? "target " + (m.getTarget() == p ? "player" : m.getTarget()) + ", distance " + (int) m.distanceTo(p)
                    + ", its chunk ticks entities " + l.isPositionEntityTicking(m.blockPosition()) + ", age " + m.tickCount : "gone"));
            report.add("[info] no sight: walker spawned 19 blocks from a walled-in player, 15 s later " + (b instanceof com.heliosphere.planets.tech.TechMob m ? "distance " + String.format("%.1f", m.distanceTo(p)) + ", sees " + m.hasLineOfSight(p) : "gone"));
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(200))) m.discard();
            // turrets against a squad: two laser turrets and an autocannon (charged, the player's), six machines 40 blocks out
            for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) for (int h = 0; h <= 3; h++)
                l.setBlock(new net.minecraft.core.BlockPos(o[0] + i, o[1] + h, o[2] + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            var kinds = new com.heliosphere.planets.defense.mk.TurretKind[]{com.heliosphere.planets.defense.mk.TurretKind.LASER, com.heliosphere.planets.defense.mk.TurretKind.AUTOCANNON, com.heliosphere.planets.defense.mk.TurretKind.LASER};
            for (int k = 0; k < 3; k++) {
                var pos = new net.minecraft.core.BlockPos(o[0] - 6 + k * 6, o[1], o[2] + 6);
                l.setBlock(pos, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(kinds[k]).defaultBlockState(), 3);
                var be = (com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(pos);
                be.adopt(be.capacity(), 1, p.getUUID());
                be.setEnergy(be.capacity());
            }
            String[] squad = {"siege_walker", "siege_walker", "security_walker", "security_walker", "mortar_walker", "emp_spider"};
            for (int k = 0; k < squad.length; k++) {
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, squad[k], o[0] - 12 + k * 5 + 0.5, o[1], o[2] + 46.5, p);
                if (m != null) m.setPersistenceRequired();
            }
        });
        int shots0 = com.heliosphere.hostiles.arsenal.Aggression.turretShots, ko0 = com.heliosphere.planets.defense.mk.SentryBlockEntity.knockedOut;
        ctx.waitTicks(200);
        look(ctx, 0, 5);
        shot(ctx, "aggro_turrets");
        ctx.waitTicks(300);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            StringBuilder b = new StringBuilder();
            for (int k = 0; k < 3; k++)
                if (l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] - 6 + k * 6, o[1], o[2] + 6)) instanceof com.heliosphere.planets.defense.mk.SentryBlockEntity be)
                    b.append(' ').append(be.kind().id).append(' ').append((int) be.integrity()).append('/').append((int) be.maxIntegrity()).append(be.disabled() ? " DOWN" : "");
            report.add("[info] turrets vs six machines, 25 s: shots at turrets " + (com.heliosphere.hostiles.arsenal.Aggression.turretShots - shots0) + ", knocked out "
                    + (com.heliosphere.planets.defense.mk.SentryBlockEntity.knockedOut - ko0) + ";" + b + "; machines left "
                    + l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(120)).size() + ", player health " + (int) p.getHealth());
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(200))) m.discard();
            p.setHealth(5000);
        });
        // an airborne raid on the player
        cmd(sp, "execute as @p at @s run hssiege airborne 8");
        for (int k = 0; k < 6; k++) {
            ctx.waitTicks(200);
            if (k == 3) { look(ctx, 0, -10); shot(ctx, "aggro_airborne"); }
            int kk = k;
            server(sp, s -> {
                ServerPlayer p = player(s);
                int n = 0, near = 0;
                for (var m : s.overworld().getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(80))) { n++; if (m.distanceTo(p) < 30) near++; }
                report.add("[info] airborne +" + (kk + 1) * 10 + " s (client): machines " + n + ", within 30 blocks " + near + ", player health " + (int) p.getHealth());
            });
        }
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            java.util.Map<String, Integer> kinds = new java.util.TreeMap<>();
            int near = 0;
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(80))) {
                kinds.merge(m.role().id(), 1, Integer::sum);
                if (m.distanceTo(p) < 30) near++;
            }
            report.add("[info] airborne raid (difficulty 8), 45 s in: " + kinds + ", within 30 blocks " + near + ", player health 5000 -> " + (int) p.getHealth());
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(200))) m.discard();
            p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20);
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        });
    }

    /** Each jetpack, jump held for two seconds: on Earth the standard and heavy packs climb, the low-g pack cannot; on the Moon it can. */
    private void jetpack(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "gamemode survival @a");
        cmd(sp, "effect give @a resistance infinite 4 true");
        String[][] runs = {{"jetpack", "minecraft:overworld"}, {"heavy_jetpack", "minecraft:overworld"}, {"rcs_pack", "minecraft:overworld"}, {"rcs_pack", "heliosphere:moon"}, {"adaptive_jetpack", "heliosphere:moon"}};
        for (String[] run : runs) {
            cmd(sp, "execute in " + run[1] + " run tp @p 7600 200 7600");
            ctx.waitTicks(40);
            double[] y0 = new double[1];
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = p.level();
                int g = Math.max(170, l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ()) + 3);   // a stone platform in the open air (not the sea)
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                    l.setBlock(new net.minecraft.core.BlockPos(p.getBlockX() + dx, g - 1, p.getBlockZ() + dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                p.teleportTo(p.getBlockX() + 0.5, g + 0.1, p.getBlockZ() + 0.5);
                p.getAbilities().flying = false; p.onUpdateAbilities();
                var pack = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get(run[0]));
                com.heliosphere.planets.gear.JetpackItem.setFuel(pack, com.heliosphere.planets.gear.JetpackItem.TANK);
                p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, pack);
                y0[0] = g;
            });
            ctx.waitTicks(10);
            ctx.runOnClient(mc -> mc.options.keyJump.setDown(true));
            ctx.waitTicks(40);
            if (run[0].equals("jetpack")) { ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK)); ctx.waitTicks(2); shot(ctx, "jetpack_flight"); ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON)); }
            server(sp, s -> {
                ServerPlayer p = player(s);
                report.add("[info] " + run[0] + " in " + run[1] + " (g " + String.format("%.2f", com.heliosphere.core.env.Environment.gravity(p.level())) + "): risen "
                        + String.format("%.1f", p.getY() - y0[0]) + " blocks in 2 s, fuel left " + com.heliosphere.planets.gear.JetpackItem.fuel(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)) + ", kicked " + !p.connection.isAcceptingMessages());
            });
            ctx.runOnClient(mc -> mc.options.keyJump.setDown(false));
            if (run[0].equals("rcs_pack") && run[1].contains("moon")) {           // sneak holds still in the air
                ctx.runOnClient(mc -> mc.options.keyShift.setDown(true));
                double[] yh = new double[1];
                server(sp, s -> yh[0] = player(s).getY());
                ctx.waitTicks(30);
                server(sp, s -> report.add("[info] rcs hold on the Moon: moved " + String.format("%.2f", player(s).getY() - yh[0]) + " blocks in 1.5 s"));
                ctx.runOnClient(mc -> mc.options.keyShift.setDown(false));
            }
            ctx.waitTicks(60);
        }
        cmd(sp, "gamemode creative @a");
        server(sp, s -> player(s).setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY));
    }

    /** The lag fixes: experience orbs clump (no experience lost); a machine still walks up to a player 30 blocks off. */
    private void perf(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 8300 200 8300");
        ctx.waitTicks(60);
        int[] total = {0};
        double[] d0 = new double[1];
        com.heliosphere.planets.tech.TechMob[] bot = new com.heliosphere.planets.tech.TechMob[1];
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            int x0 = p.getBlockX(), z0 = p.getBlockZ(), y0 = 190;
            for (int dx = -40; dx <= 40; dx++) for (int dz = -6; dz <= 6; dz++) {
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + dx, y0 - 1, z0 + dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                for (int dy = 0; dy < 5; dy++) l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + dx, y0 + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            }
            for (int i = 0; i < 30; i++) {
                int v = 1 + i % 7 * 3;
                total[0] += v;
                l.addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(l, x0 + 20 + (i % 5) * 0.3, y0 + 0.2, z0 + (i / 5) * 0.3, v));
            }
            p.teleportTo(x0 - 30.5, y0, z0 + 0.5);
            bot[0] = com.heliosphere.planets.tech.TechCombat.spawn(l, "security_walker", x0 + 0.5, y0, z0 + 0.5, p);
            d0[0] = bot[0] == null ? -1 : bot[0].distanceTo(p);
        });
        cmd(sp, "gamemode survival @a");
        cmd(sp, "effect give @a resistance infinite 255 true");
        ctx.waitTicks(200);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var orbs = l.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, p.getBoundingBox().inflate(80));
            int sum = 0;
            for (var o : orbs) sum += o.getValue() * ((com.heliosphere.core.perf.mixin.ExperienceOrbAccess) o).heliosphere$count();
            report.add((orbs.size() <= 3 && sum == total[0] ? "[ok] " : "[FAIL] ") + "orbs: 30 of mixed values became " + orbs.size() + ", experience " + sum + "/" + total[0]);
            if (bot[0] != null) report.add((bot[0].distanceTo(p) < d0[0] - 10 ? "[ok] " : "[FAIL] ") + "machine closing in with throttled paths: " + String.format("%.1f -> %.1f", d0[0], bot[0].distanceTo(p)) + " blocks in 10 s");
            if (bot[0] != null) bot[0].discard();
        });
        cmd(sp, "effect clear @a");
        cmd(sp, "gamemode creative @a");
    }

    /** Player weapon damage x2.5 against robots on the Moon (not against players); the gun tooltip shows it. */
    private void damage25(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 7700 200 7700");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            for (String id : new String[]{"security_walker", "hunter_drone", "titan_walker"}) {
                var a = com.heliosphere.planets.tech.TechCombat.spawn(l, id, p.getX() + 6, p.getY() + 3, p.getZ(), null);
                var b = com.heliosphere.planets.tech.TechCombat.spawn(l, id, p.getX() - 6, p.getY() + 3, p.getZ(), null);
                if (a == null || b == null) { report.add("[info] no " + id); continue; }
                a.setNoAi(true); b.setNoAi(true);
                float ha = a.getHealth(), hb = b.getHealth();
                a.hurtServer(l, l.damageSources().playerAttack(p), 10f);
                b.hurtServer(l, l.damageSources().generic(), 10f);
                float da = ha - a.getHealth(), db = hb - b.getHealth();
                report.add((da > db * 2.2f ? "[ok] " : "[FAIL] ") + id + " (hp " + ha + "): 10 from the player took " + String.format("%.1f", da) + ", 10 from elsewhere took " + String.format("%.1f", db));
                a.discard(); b.discard();
            }
            var gun = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("sniper_rifle"));
            var lines = gun.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(l), p, net.minecraft.world.item.TooltipFlag.NORMAL);
            for (var line : lines) if (line.getString().contains("90") || line.getString().contains("225")) report.add("[info] sniper tooltip: " + line.getString());
        });
    }

    /** Hits a player takes from a machine's ordinary 30-point shot: bare, in a space suit, in netherite. */
    private void armour36(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 7800 200 7800");
        ctx.waitTicks(40);
        cmd(sp, "gamemode survival @a");
        cmd(sp, "effect clear @a");
        String[][] sets = {{"heliosphere:space_suit_helmet", "heliosphere:space_suit_chestplate", "heliosphere:space_suit_leggings", "heliosphere:space_suit_boots"},
                {"minecraft:iron_helmet", "minecraft:iron_chestplate", "minecraft:iron_leggings", "minecraft:iron_boots"},
                {"minecraft:netherite_helmet", "minecraft:netherite_chestplate", "minecraft:netherite_leggings", "minecraft:netherite_boots"},
                {"heliosphere:us_ocp_helmet", "heliosphere:us_ocp_chestplate", "heliosphere:us_ocp_leggings", "heliosphere:us_ocp_boots"}};
        String[] names = {"space suit", "iron", "netherite", "US OCP"};
        net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
        for (int k = 0; k < sets.length; k++) {
            final int kk = k;
            server(sp, s -> {
                ServerPlayer p = player(s);
                for (int i = 0; i < 4; i++) {
                    var item = sets[kk].length == 0 ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.Identifier.parse(sets[kk][i])).orElse(null);
                    p.setItemSlot(slots[i], item == null ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(item));
                }
                p.setHealth(p.getMaxHealth());
            });
            ctx.waitTicks(3);
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = p.level();
                var bot = com.heliosphere.planets.tech.TechCombat.spawn(l, "hunter_drone", p.getX() + 5, p.getY() + 3, p.getZ(), null);
                if (bot == null) { report.add("[FAIL] no drone"); return; }
                bot.setNoAi(true);
                p.invulnerableTime = 0;
                p.hurtServer(l, l.damageSources().mobAttack(bot), 30f);
                float took = p.getMaxHealth() - p.getHealth();
                report.add((kk == 4 || took < 7 ? "[ok] " : "[FAIL] ") + names[kk] + " (armour " + p.getArmorValue() + ", toughness " + String.format("%.0f", p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS))
                        + "): a 30-point machine hit takes " + String.format("%.1f", took) + " -> " + (took <= 0 ? "-" : String.valueOf((int) Math.ceil(20 / took))) + " hits from full health");
                bot.discard();
                p.setHealth(p.getMaxHealth());
            });
            ctx.waitTicks(3);
        }
        server(sp, s -> {
            ServerPlayer p = player(s);
            for (int i = 0; i < 4; i++) p.setItemSlot(slots[i], net.minecraft.world.item.ItemStack.EMPTY);
            report.add("[info] turret damage now: laser Mk0 " + com.heliosphere.planets.defense.mk.TurretKind.LASER.damage(0) + ", rail Mk5 " + com.heliosphere.planets.defense.mk.TurretKind.RAIL.damage(5));
        });
        cmd(sp, "gamemode creative @a");
    }

    /** The ward generator: a player inside gets the buffs, machines inside are slowed, malfunction now and then and wear down. */
    private void ward(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 7900 200 7900");
        ctx.waitTicks(60);
        int[] o = new int[3];
        float[] hp0 = new float[4];
        java.util.List<com.heliosphere.planets.tech.TechMob> bots = new java.util.ArrayList<>();
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            int x0 = p.getBlockX(), z0 = p.getBlockZ(), g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            o[0] = x0; o[1] = g; o[2] = z0;
            var at = new net.minecraft.core.BlockPos(x0, g, z0);
            l.setBlockAndUpdate(at, com.heliosphere.planets.defense.ward.Wards.GENERATOR.defaultBlockState());
            ((com.heliosphere.planets.defense.ward.WardGeneratorBlockEntity) l.getBlockEntity(at)).setEnergy(80_000);
            p.teleportTo(x0 + 2.5, g, z0 + 0.5);
            String[] ids = {"security_walker", "siege_walker", "hunter_drone", "security_walker"};
            for (int i = 0; i < ids.length; i++) {
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, ids[i], x0 + 12 + i * 3, g + 1 + (ids[i].contains("drone") ? 3 : 0), z0 + 12, null);
                bots.add(m); hp0[i] = m.getHealth();
            }
            var far = com.heliosphere.planets.tech.TechCombat.spawn(l, "security_walker", x0 + 60, g + 1, z0, null);
            bots.add(far);
        });
        cmd(sp, "gamemode creative @a");
        ctx.waitTicks(200);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            report.add("[info] ward: player regeneration " + p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION) + ", resistance " + p.hasEffect(net.minecraft.world.effect.MobEffects.RESISTANCE)
                    + "; malfunctions " + com.heliosphere.planets.defense.ward.WardGeneratorBlockEntity.malfunctions + ", wear ticks " + com.heliosphere.planets.defense.ward.WardGeneratorBlockEntity.drained);
            for (int i = 0; i < 4; i++) {
                var m = bots.get(i);
                report.add("[info] ward: " + m.getType().getDescription().getString() + " health " + String.format("%.0f/%.0f", m.getHealth(), hp0[i]) + " in 10 s, slowed " + m.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) + ", alive " + m.isAlive());
            }
            var far = bots.get(4);
            report.add("[info] ward: machine 60 blocks away slowed " + far.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) + ", health " + far.getHealth() + "/" + far.getMaxHealth());
            p.teleportTo(o[0] - 6.5, o[1] + 4, o[2] - 6.5);
        });
        look(ctx, 225, 15);
        ctx.waitTicks(10);
        shot(ctx, "ward_field");
        server(sp, s -> { for (var m : bots) m.discard(); });
    }

    /** Blast-proof concrete and glass next to plain stone under a level-10 machine warhead crater and a bunker buster's bore. */
    private void blastProof(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 8100 200 8100");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            int x0 = p.getBlockX(), y0 = 190, z0 = p.getBlockZ();
            var con = com.heliosphere.planets.defense.ward.Wards.BLAST_CONCRETE.defaultBlockState();
            var gl = com.heliosphere.planets.defense.ward.Wards.BLAST_GLASS.defaultBlockState();
            for (int dx = -6; dx <= 6; dx++) for (int dy = -6; dy <= 6; dy++) {
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + dx, y0 + dy, z0), dx < -2 ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : dx < 2 ? gl : con);
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + dx, y0 + dy, z0 + 1), net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState());
            }
            com.heliosphere.hostiles.arsenal.MachineBlast.crater(l, new net.minecraft.world.phys.Vec3(x0 + 0.5, y0 + 0.5, z0 - 1.5),
                    com.heliosphere.planets.defense.sam.MachineWarheads.crater(10), com.heliosphere.planets.defense.sam.MachineWarheads.resistanceLimit(10));
            l.explode(null, x0 + 0.5, y0 + 0.5, z0 - 1.5, 8f, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
            int stone = 0, glass = 0, concrete = 0, obsidian = 0;
            for (int dx = -6; dx <= 6; dx++) for (int dy = -6; dy <= 6; dy++) {
                var st = l.getBlockState(new net.minecraft.core.BlockPos(x0 + dx, y0 + dy, z0));
                if (st.is(net.minecraft.world.level.block.Blocks.STONE)) stone++;
                if (st.is(com.heliosphere.planets.defense.ward.Wards.BLAST_GLASS)) glass++;
                if (st.is(com.heliosphere.planets.defense.ward.Wards.BLAST_CONCRETE)) concrete++;
                if (l.getBlockState(new net.minecraft.core.BlockPos(x0 + dx, y0 + dy, z0 + 1)).is(net.minecraft.world.level.block.Blocks.OBSIDIAN)) obsidian++;
            }
            report.add((glass == 4 * 13 && concrete == 5 * 13 ? "[ok] " : "[FAIL] ") + "level-10 warhead crater + an 8-power blast: stone left " + stone + "/52, blast glass " + glass + "/52, blast concrete " + concrete + "/65, obsidian behind " + obsidian + "/169");
            p.teleportTo(x0 + 0.5, y0 + 2, z0 - 12.5);
        });
        look(ctx, 0, 10);
        ctx.waitTicks(20);
        shot(ctx, "blast_proof_wall");
    }

    /** A jetpack clicked onto a space suit chestplate: the suit flies (double tap), keeps its protection, and the pack comes back off. */
    private void suitJet(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "gamemode survival @a");
        cmd(sp, "effect give @a resistance infinite 4 true");
        cmd(sp, "execute in minecraft:overworld run tp @p 7600 200 7600");
        ctx.waitTicks(60);
        double[] y0 = new double[1];
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var inv = p.getInventory();
            inv.clearContent();
            var suit = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("space_suit_chestplate"));
            var pack = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("adaptive_jetpack"));
            com.heliosphere.planets.gear.JetpackItem.setFuel(pack, com.heliosphere.planets.gear.JetpackItem.TANK);
            inv.setItem(9, suit);
            net.minecraft.world.inventory.Slot slot = null;
            for (var sl : p.inventoryMenu.slots) if (sl.container == inv && sl.getContainerSlot() == 9) slot = sl;
            boolean fitted = pack.overrideStackedOnOther(slot, net.minecraft.world.inventory.ClickAction.PRIMARY, p);
            var worn = inv.getItem(9);
            report.add("[info] suit+jetpack fitted " + fitted + ", pack left " + pack.getCount() + ", kind on suit " + com.heliosphere.planets.gear.JetpackItem.kindOn(worn)
                    + ", fuel " + com.heliosphere.planets.gear.JetpackItem.fuel(worn) + ", item " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(worn.getItem()));
            for (var es : new String[]{"helmet", "leggings", "boots"})
                p.setItemSlot(es.equals("helmet") ? net.minecraft.world.entity.EquipmentSlot.HEAD : es.equals("leggings") ? net.minecraft.world.entity.EquipmentSlot.LEGS : net.minecraft.world.entity.EquipmentSlot.FEET,
                        new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("space_suit_" + es)));
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, worn.copy());
            inv.setItem(9, net.minecraft.world.item.ItemStack.EMPTY);
            var prot = com.heliosphere.core.env.SpaceSuits.of(p);
            report.add("[info] suit protection with the pack on: " + prot + ", jetpack worn " + com.heliosphere.planets.gear.Jetpacks.worn(p));
            int g = Math.max(170, l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ()) + 3);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                l.setBlock(new net.minecraft.core.BlockPos(p.getBlockX() + dx, g - 1, p.getBlockZ() + dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            p.teleportTo(p.getBlockX() + 0.5, g + 0.1, p.getBlockZ() + 0.5);
            p.getAbilities().flying = false; p.onUpdateAbilities();
            y0[0] = g;
        });
        ctx.waitTicks(40);
        ctx.runOnClient(mc -> report.add("[info] client before: y " + String.format("%.2f", mc.player.getY()) + " onGround " + mc.player.onGround() + " screen " + mc.screen
                + " worn " + com.heliosphere.planets.gear.Jetpacks.worn(mc.player) + " fuel " + com.heliosphere.planets.gear.JetpackItem.fuel(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST))));
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(true)); ctx.waitTicks(3);
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(false)); ctx.waitTicks(2);
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(true));
        for (int t = 0; t < 4; t++) {
            ctx.waitTicks(10);
            ctx.runOnClient(mc -> report.add("[info] client: y " + String.format("%.2f", mc.player.getY()) + " vy " + String.format("%.3f", mc.player.getDeltaMovement().y) + " onGround " + mc.player.onGround()));
        }
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK)); ctx.waitTicks(2);
        shot(ctx, "suit_jetpack");
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        ctx.runOnClient(mc -> mc.options.keyJump.setDown(false));
        server(sp, s -> {
            ServerPlayer p = player(s);
            var chest = p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            report.add("[info] suit jetpack (overworld): risen " + String.format("%.1f", p.getY() - y0[0]) + " blocks, fuel left " + com.heliosphere.planets.gear.JetpackItem.fuel(chest));
            // take it back off: right-click with an empty cursor
            var inv = p.getInventory();
            inv.setItem(10, chest.copy());
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
            net.minecraft.world.inventory.Slot slot = null;
            for (var sl : p.inventoryMenu.slots) if (sl.container == inv && sl.getContainerSlot() == 10) slot = sl;
            net.minecraft.world.item.ItemStack[] carried = {net.minecraft.world.item.ItemStack.EMPTY};
            boolean off = inv.getItem(10).overrideOtherStackedOnMe(net.minecraft.world.item.ItemStack.EMPTY, slot, net.minecraft.world.inventory.ClickAction.SECONDARY, p,
                    net.minecraft.world.entity.SlotAccess.of(() -> carried[0], v -> carried[0] = v));
            report.add("[info] pack taken off " + off + ": " + carried[0] + " fuel " + com.heliosphere.planets.gear.JetpackItem.fuel(carried[0]) + ", suit still has kind " + com.heliosphere.planets.gear.JetpackItem.kindOn(inv.getItem(10)));
        });
        cmd(sp, "gamemode creative @a");
    }

    /** The recovery wrench on a rocket on its pad packs the whole rocket into one item; the item stands it back up. */
    private void packRocket(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 8000 200 8000");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        int x = 8000, z = 8000, y = 200;
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            p.getInventory().clearContent();
            for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
                for (int dy = 0; dy < 60; dy++) l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + dx, y + dy, z + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + dx, y - 1, z + dz), Math.abs(dx) <= 4 && Math.abs(dz) <= 4
                        ? com.heliosphere.core.Reg.getBlock("launch_pad").defaultBlockState() : net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
            }
            var stack = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("rocket_qiming_1"));
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            var hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(x + 0.5, y, z + 0.5), net.minecraft.core.Direction.UP, new net.minecraft.core.BlockPos(x, y - 1, z), false);
            report.add("[info] place qiming 1: " + stack.useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit)));
        });
        ctx.waitTicks(30);
        int[] parts = new int[1];
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var box = new net.minecraft.world.phys.AABB(x - 6, y - 4, z - 6, x + 6, y + 80, z + 6);
            var list = l.getEntitiesOfClass(com.heliosphere.rocketry.entity.RocketEntity.class, box);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("rocket_recovery_tool")));
            if (!list.isEmpty()) {
                var r = list.get(0);
                parts[0] = r.structure().parts().size();
                var res = net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(p, l, net.minecraft.world.InteractionHand.MAIN_HAND, r, null);
                report.add("[info] wrench on the rocket entity (" + parts[0] + " parts): " + res + ", entity removed " + r.isRemoved());
            } else {                                             // still blocks: the wrench on a part block
                var hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(x + 0.5, y + 1, z + 0.5), net.minecraft.core.Direction.NORTH, new net.minecraft.core.BlockPos(x, y + 1, z), false);
                var res = p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
                report.add("[info] wrench on a rocket block: " + res);
            }
            int packed = 0, loose = 0;
            net.minecraft.world.item.ItemStack got = net.minecraft.world.item.ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                var it = p.getInventory().getItem(i);
                if (it.is(com.heliosphere.core.Reg.get("packed_rocket"))) { packed += it.getCount(); got = it; }
                else if (!it.isEmpty() && !it.is(com.heliosphere.core.Reg.get("rocket_recovery_tool"))) loose += it.getCount();
            }
            report.add((packed == 1 && loose == 0 ? "[ok] " : "[FAIL] ") + "recovered: " + packed + " packed rocket(s) named '" + got.getHoverName().getString() + "', " + loose + " loose parts");
            int left = 0;
            for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) for (int dy = 0; dy < 60; dy++)
                if (l.getBlockState(new net.minecraft.core.BlockPos(x + dx, y + dy, z + dz)).getBlock() instanceof com.heliosphere.rocketry.part.RocketPartBlock) left++;
            report.add("[info] rocket blocks left on the pad: " + left + ", entities left " + l.getEntitiesOfClass(com.heliosphere.rocketry.entity.RocketEntity.class, box).size());
            if (!got.isEmpty()) {
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, got.copy());
                var hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(x + 0.5, y, z + 0.5), net.minecraft.core.Direction.UP, new net.minecraft.core.BlockPos(x, y - 1, z), false);
                report.add("[info] place the packed rocket: " + p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit)) + ", in hand after " + p.getMainHandItem().getCount());
            }
        });
        ctx.waitTicks(30);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var box = new net.minecraft.world.phys.AABB(x - 6, y - 4, z - 6, x + 6, y + 80, z + 6);
            var list = l.getEntitiesOfClass(com.heliosphere.rocketry.entity.RocketEntity.class, box);
            int blocks = 0;
            for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) for (int dy = 0; dy < 60; dy++)
                if (l.getBlockState(new net.minecraft.core.BlockPos(x + dx, y + dy, z + dz)).getBlock() instanceof com.heliosphere.rocketry.part.RocketPartBlock) blocks++;
            int n = list.isEmpty() ? blocks : list.get(0).structure().parts().size();
            report.add((n == parts[0] || parts[0] == 0 ? "[ok] " : "[FAIL] ") + "rocket stood back up: " + (list.isEmpty() ? blocks + " blocks" : "entity with " + n + " parts, propellant " + String.format("%.0f", list.get(0).structure().totalPropellant())));
            p.teleportTo(x + 0.5, y + 2, z - 14.5);
        });
        look(ctx, 0, -20);
        ctx.waitTicks(20);
        shot(ctx, "packed_rocket_placed");
        cmd(sp, "gamemode creative @a");
    }

    /** Fresh chunks on the Moon, Mars and Venus: every Earth ore there besides the local deposits. */
    private void planetOres(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        for (String w : new String[]{"moon", "mars", "mercury", "ceres"}) {
            cmd(sp, "execute in heliosphere:" + w + " run tp @p 20000 300 20000");
            ctx.waitTicks(100);
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = p.level();
                java.util.Map<String, Integer> n = new java.util.TreeMap<>();
                int cx = p.getBlockX() >> 4, cz = p.getBlockZ() >> 4;
                var m = new net.minecraft.core.BlockPos.MutableBlockPos();
                for (int ax = cx - 1; ax <= cx + 1; ax++) for (int az = cz - 1; az <= cz + 1; az++) {
                    var c = l.getChunk(ax, az);
                    for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
                        int top = c.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, x, z);
                        for (int y = Math.max(l.getMinY(), top - 260); y <= top; y++) {
                            var st = c.getBlockState(m.set((ax << 4) + x, y, (az << 4) + z));
                            String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
                            if (id.endsWith("_ore") || id.equals("oil_sand")) n.merge(id.replace("deepslate_", ""), 1, Integer::sum);
                        }
                    }
                }
                report.add("[info] " + w + ": " + n.size() + " Earth ore kinds in 3x3 fresh chunks: " + n);
            });
        }
    }

    /** The guns rebuilt after the sketches, in hand: hip, aimed down the sights for two of them, and seen from outside. */
    private void skins(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 7000 140 7000");
        cmd(sp, "time set 6000");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 30; dz++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int dy = 0; dy < 8; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            p.getAbilities().flying = false; p.onUpdateAbilities();
        });
        look(ctx, 0, 0);
        String[] guns = {"assault_rifle", "battle_rifle", "burst_carbine", "compact_smg", "smg", "machine_pistol", "designated_marksman_rifle", "bolt_rifle", "sniper_rifle", "light_machine_gun", "rotary_cannon"};
        for (String id : guns) {
            server(sp, s -> player(s).setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get(id))));
            ctx.waitTicks(12);
            shot(ctx, "skin_" + id);
        }
        for (String id : new String[]{"assault_rifle", "bolt_rifle"}) {
            server(sp, s -> player(s).setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get(id))));
            ctx.runOnClient(mc -> mc.options.keyUse.setDown(true));
            ctx.waitTicks(25);
            shot(ctx, "skin_aim_" + id);
            ctx.runOnClient(mc -> mc.options.keyUse.setDown(false));
            ctx.waitTicks(5);
        }
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
        for (String id : new String[]{"rotary_cannon", "battle_rifle"}) {
            server(sp, s -> player(s).setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get(id))));
            ctx.waitTicks(12);
            shot(ctx, "skin_third_" + id);
        }
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
    }

    /** The grid: an RTG feeds a battery bank 300 blocks of cable away; a wind turbine up on a mast; a lithium cabinet. */
    private void power(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 6400 140 6400");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0) + 3;
            o[0] = x0; o[1] = g; o[2] = z0;
            var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
            var cable = com.heliosphere.core.Reg.getBlock("cable").defaultBlockState();
            for (int cx = (x0 >> 4) - 1; cx <= ((x0 + 302) >> 4) + 1; cx++) l.setChunkForced(cx, z0 >> 4, true);   // the whole line stays loaded
            for (int i = 0; i <= 302; i++) {                             // a long line on a stone causeway
                l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g - 1, z0), stone, 2);
                if (i >= 1 && i <= 300) l.setBlock(new net.minecraft.core.BlockPos(x0 + i, g, z0), cable, 3);
            }
            var rtg = new net.minecraft.core.BlockPos(x0, g, z0);
            l.setBlock(rtg, com.heliosphere.core.Reg.getBlock("rtg").defaultBlockState(), 3);
            l.setBlock(new net.minecraft.core.BlockPos(x0 + 301, g, z0), com.heliosphere.core.Reg.getBlock("battery_bank").defaultBlockState(), 3);
            l.setBlock(new net.minecraft.core.BlockPos(x0, g, z0 + 1), com.heliosphere.core.Reg.getBlock("lithium_battery_cabinet").defaultBlockState(), 3);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("plutonium_238"), 2));
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(rtg), net.minecraft.core.Direction.UP, rtg, false);
            report.add("[info] rtg fuelled: " + p.gameMode.useItemOn(p, l, p.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND, hit) + " hand " + p.getMainHandItem().getCount());
            // a wind turbine on a 30-block mast
            for (int dy = 0; dy < 30; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 - 6, g + dy, z0 - 4), net.minecraft.world.level.block.Blocks.IRON_BARS.defaultBlockState(), 3);
            l.setBlock(new net.minecraft.core.BlockPos(x0 - 6, g + 30, z0 - 4), com.heliosphere.core.Reg.getBlock("wind_turbine").defaultBlockState(), 3);
            p.teleportTo(x0 - 6.5, g + 28, z0 + 4.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        look(ctx, 180, -20);
        ctx.waitTicks(200);
        server(sp, s -> {
            var l = s.overworld();
            var bank = l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + 301, o[1], o[2]));
            var cab = l.getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2] + 1));
            var rtg = l.getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2]));
            var wind = l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] - 6, o[1] + 30, o[2] - 4));
            report.add("[info] grid: sinks found from the RTG " + com.heliosphere.core.machine.GridNet.sinks(l, new net.minecraft.core.BlockPos(o[0], o[1], o[2])));
            report.add("[info] power after 10 s: bank 300 blocks away " + ((com.heliosphere.core.machine.EnergyNode) bank).energy()
                    + ", lithium cabinet " + ((com.heliosphere.core.machine.EnergyNode) cab).energy() + ", rtg " + ((com.heliosphere.core.machine.EnergyNode) rtg).energy()
                    + ", wind rate " + ((com.heliosphere.industry.power.PowerBlockEntity) wind).rate());
        });
        shot(ctx, "power_turbine");
    }

    /** The air-defence battery pack powers a radar and a launcher nearby without cables, and keeps its charge when picked up. */
    private void battery(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 2400 140 2400");
        ctx.waitTicks(60);
        sp.getClientWorld().waitForChunksRender();
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0 + 10);
            for (int dx = -14; dx <= 14; dx++) for (int dz = -2; dz <= 22; dz++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                for (int dy = 0; dy < 8; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
            o[0] = x0; o[1] = g; o[2] = z0;
            var radar = new net.minecraft.core.BlockPos(x0 - 6, g, z0 + 12);
            var launcher = new net.minecraft.core.BlockPos(x0 + 6, g, z0 + 12);
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, radar, p, null).setEnergy(0);
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, launcher, p, null).setEnergy(0);
            var bat = new net.minecraft.core.BlockPos(x0, g, z0 + 6);
            var bs = com.heliosphere.planets.defense.sam.SamSites.BATTERY.defaultBlockState();
            l.setBlock(bat, bs, 3);
            com.heliosphere.planets.defense.sam.SamSites.BATTERY.setPlacedBy(l, bat, bs, p, new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.sam.SamSites.BATTERY));
            p.teleportTo(x0 + 0.5, g + 2.5, z0 - 3.5);
        });
        look(ctx, 0, 18);
        ctx.waitTicks(120);
        server(sp, s -> {
            var l = s.overworld();
            var radarBe = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, o[0], o[1], o[2]);
            long r = radarBe.energy();
            long t = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, o[0], o[1], o[2]).energy();
            long b = ((com.heliosphere.core.machine.EnergyNode) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2] + 6))).energy();
            report.add("[info] battery after 6 s: radar " + r + " (on " + radarBe.active() + "), launcher " + t + ", battery " + b);
            ServerPlayer p = player(s);
            var bp = new net.minecraft.core.BlockPos(o[0], o[1], o[2] + 6);
            l.getBlockState(bp).useWithoutItem(l, p, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(bp), net.minecraft.core.Direction.UP, bp, false));
        });
        ctx.waitTicks(5);
        shot(ctx, "battery_field");
        look(ctx, 0, 40);
        server(sp, s -> player(s).teleportTo(o[0] + 0.5, o[1] + 1.2, o[2] + 3.6));
        ctx.waitTicks(10);
        shot(ctx, "battery_close");
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var pos = new net.minecraft.core.BlockPos(o[0], o[1], o[2] + 6);
            boolean broke = p.gameMode.destroyBlock(pos);
            var drops = s.overworld().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(3));
            String what = drops.stream().map(e -> e.getItem().getItem() + " x" + e.getItem().getCount() + " energy "
                    + com.heliosphere.planets.defense.sam.FieldBatteryItem.stored(e.getItem())).toList().toString();
            report.add("[info] battery picked up: broke=" + broke + " drops " + what);
        });
        cmd(sp, "gamemode creative @a");
    }

    /** The food synthesizer: hosts the industry machine, cooks a shake (one bucket back, not two), and the shake buffs. */
    private void food(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 14000 140 14000");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            com.heliosphere.core.machine.MachineType.ensureLoaded();
            var type = com.heliosphere.core.machine.MachineType.get("food_synthesizer");
            boolean kit = false;
            for (var r : com.heliosphere.core.machine.MachineType.get("assembly_station").recipes())
                if (r.outputs.get(0).stack().getItem() == com.heliosphere.industry.kitchen.Kitchen.BLOCK.asItem()) kit = true;
            report.add("[info] food synthesizer: recipes " + type.recipes().size() + ", meals " + com.heliosphere.industry.kitchen.Kitchen.MEALS.size() + ", built in the assembly station " + kit);
            var pos = p.blockPosition().offset(2, 0, 0);
            o[0] = pos.getX(); o[1] = pos.getY(); o[2] = pos.getZ();
            l.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            l.setBlock(pos, com.heliosphere.industry.kitchen.Kitchen.BLOCK.defaultBlockState(), 3);
            var be = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(pos);
            be.setEnergy(be.capacity());
            be.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MILK_BUCKET));
            be.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COCOA_BEANS, 2));
            be.setItem(2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EGG, 1));
            p.openMenu(be);
        });
        ctx.waitTicks(40);
        shot(ctx, "food_synthesizer");
        ctx.runOnClient(mc -> { if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> cs) mc.gameMode.handleInventoryButtonClick(cs.getMenu().containerId, 0); });
        for (int k = 0; k < 50; k++) {
            ctx.waitTicks(10);
            server(sp, s -> { var be = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2])); be.setEnergy(be.capacity()); });
        }
        shot(ctx, "food_synthesizer_done");
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            var be = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2]));
            StringBuilder b = new StringBuilder();
            for (int k = 0; k < be.getContainerSize(); k++) if (!be.getItem(k).isEmpty()) b.append(" [").append(k).append("] ").append(be.getItem(k));
            report.add("[info] shake cooked from 1 milk bucket, 2 cocoa, 1 egg:" + b);
            // a second, different recipe: stew
            for (int k = 0; k < be.getContainerSize(); k++) be.setItem(k, net.minecraft.world.item.ItemStack.EMPTY);
            be.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BEEF, 1));
            be.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.POTATO, 2));
            be.setItem(2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CARROT, 2));
        });
        ctx.runOnClient(mc -> { if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> cs) mc.gameMode.handleInventoryButtonClick(cs.getMenu().containerId, 0); });
        for (int k = 0; k < 60; k++) {
            ctx.waitTicks(10);
            server(sp, s -> { var be = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2])); be.setEnergy(be.capacity()); });
        }
        ctx.runOnClient(mc -> mc.setScreen(null));
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            var be = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2]));
            StringBuilder b = new StringBuilder();
            for (int k = 0; k < be.getContainerSize(); k++) if (!be.getItem(k).isEmpty()) b.append(" [").append(k).append("] ").append(be.getItem(k));
            report.add("[info] stew cooked from beef, 2 potatoes, 2 carrots:" + b);
            // eating: every meal in turn, on an empty stomach
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            for (var e : com.heliosphere.industry.kitchen.Kitchen.MEALS.entrySet()) {
                p.removeAllEffects();
                p.getFoodData().setFoodLevel(4);
                var stack = new net.minecraft.world.item.ItemStack(e.getValue(), 2);
                var left = stack.finishUsingItem(l, p);
                StringBuilder fx = new StringBuilder();
                for (var i : p.getActiveEffects()) fx.append(' ').append(i.getEffect().getRegisteredName().replace("minecraft:", "")).append(' ').append(i.getAmplifier() + 1).append('/').append(i.getDuration() / 20).append('s');
                report.add("[info] " + e.getKey() + ": hunger 4 -> " + p.getFoodData().getFoodLevel() + "," + fx + ", left " + left.getCount());
            }
            p.removeAllEffects();
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            // all fifteen in the hotbar and inventory for a look
            int slot = 0;
            for (var m : com.heliosphere.industry.kitchen.Kitchen.MEALS.values()) p.getInventory().setItem(slot++, new net.minecraft.world.item.ItemStack(m, 1 + slot % 3));
            p.getInventory().setItem(slot, new net.minecraft.world.item.ItemStack(com.heliosphere.industry.kitchen.Kitchen.BLOCK));
        });
        ctx.waitTicks(10);
        ctx.runOnClient(mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        ctx.waitTicks(10);
        shot(ctx, "food_meals");
        ctx.runOnClient(mc -> mc.setScreen(null));
        server(sp, s -> player(s).getInventory().clearContent());
    }

    /** Day 312, a difficulty-11 assault against four Mk III turrets: how the machines hold up now. */
    private void siege11(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 15600 140 15600");
        ctx.waitTicks(60);
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            l.setDayTime(312L * 24000 + 6000);
            o[0] = p.getBlockX(); o[2] = p.getBlockZ();
            o[1] = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o[0], o[2]);
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(5000);
            p.setHealth(5000);
            var kinds = new com.heliosphere.planets.defense.mk.TurretKind[]{com.heliosphere.planets.defense.mk.TurretKind.LASER, com.heliosphere.planets.defense.mk.TurretKind.AUTOCANNON,
                    com.heliosphere.planets.defense.mk.TurretKind.RAIL, com.heliosphere.planets.defense.mk.TurretKind.MISSILE};
            int[][] at = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
            for (int k = 0; k < 4; k++) {
                var pos = new net.minecraft.core.BlockPos(o[0] + at[k][0], o[1], o[2] + at[k][1]);
                l.setBlock(pos, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(kinds[k]).defaultBlockState(), 3);
                var be = (com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(pos);
                be.adopt(be.capacity(), 3, p.getUUID());
                be.setEnergy(be.capacity());
            }
        });
        cmd(sp, "execute as @p at @s run hssiege assault 11");
        for (int k = 0; k < 8; k++) {
            ctx.waitTicks(200);
            int kk = k;
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = s.overworld();
                var mobs = l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(120));
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < Math.min(3, mobs.size()); i++) b.append(' ').append(mobs.get(i).role().id()).append(' ').append((int) mobs.get(i).getHealth()).append('/').append((int) mobs.get(i).getMaxHealth());
                StringBuilder t = new StringBuilder();
                for (var be : new java.util.ArrayList<net.minecraft.world.level.block.entity.BlockEntity>()) {}
                int[][] at = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
                for (int[] a : at) if (l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + a[0], o[1], o[2] + a[1])) instanceof com.heliosphere.planets.defense.mk.SentryBlockEntity be)
                    t.append(' ').append((int) be.integrity()).append(be.disabled() ? "D" : "");
                report.add("[info] siege 11 +" + (kk + 1) * 10 + " s: machines " + mobs.size() + ";" + b + "; turrets" + t + "; player " + (int) p.getHealth());
            });
        }
        server(sp, s -> {
            ServerPlayer p = player(s);
            for (var m : s.overworld().getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(200))) m.discard();
            p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20);
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        });
    }

    /** Bunker busters come by bomber: undefended, the bomb leaves a crater and a shaft over the hidden player; with flak, the bomber or its bomb is shot down. */
    private void bomber(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        for (int round = 0; round < 2; round++) {
            boolean flak = round == 1;
            int[] o = new int[3];
            int base = 16800 + round * 600;
            cmd(sp, "execute in minecraft:overworld run tp @p " + base + " 140 " + base);
            ctx.waitTicks(60);
            int[] before = {com.heliosphere.hostiles.arsenal.Underground.bombsDropped, com.heliosphere.planets.defense.mk.Incoming.shotDown};
            server(sp, s -> {
                var l = s.overworld();
                ServerPlayer p = player(s);
                l.setDayTime(312L * 24000 + 6000);
                o[0] = p.getBlockX(); o[2] = p.getBlockZ();
                o[1] = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o[0], o[2]);
                // flat stone ground, a room 20 below it
                for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
                    for (int dy = -24; dy < 0; dy++) l.setBlock(new net.minecraft.core.BlockPos(o[0] + dx, o[1] + dy, o[2] + dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                    for (int dy = 0; dy < 30; dy++) l.setBlock(new net.minecraft.core.BlockPos(o[0] + dx, o[1] + dy, o[2] + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                }
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -20; dy <= -18; dy++)
                    l.setBlock(new net.minecraft.core.BlockPos(o[0] + dx, o[1] + dy, o[2] + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                if (flak) for (int[] a : new int[][]{{-4, 0}, {4, 0}, {0, 4}}) {
                    var pos = new net.minecraft.core.BlockPos(o[0] + a[0], o[1], o[2] + a[1]);
                    l.setBlock(pos, com.heliosphere.planets.defense.mk.Sentries.BLOCKS.get(com.heliosphere.planets.defense.mk.TurretKind.FLAK).defaultBlockState(), 3);
                    var be = (com.heliosphere.planets.defense.mk.SentryBlockEntity) l.getBlockEntity(pos);
                    be.adopt(be.capacity(), 3, p.getUUID());
                    be.setEnergy(be.capacity());
                }
                p.teleportTo(o[0] + 0.5, o[1] - 20, o[2] + 0.5);
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000);
                p.setHealth(2000);
                com.heliosphere.hostiles.arsenal.Underground.bombRun(l, p, 9, 30);
            });
            boolean[] done = {false};
            int[] k0 = {0};
            ctx.waitTicks(5);
            for (int k = 0; k < 60 && !done[0]; k++) {
                ctx.waitTicks(10);
                server(sp, s -> {
                    var l = s.overworld();
                    ServerPlayer p = player(s);
                    var jets = l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(300), m -> m.getTags().contains(com.heliosphere.hostiles.arsenal.Underground.BOMBER));
                    var bombs = l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, p.getBoundingBox().inflate(300), m -> m.spec() == com.heliosphere.planets.defense.sam.MissileSpec.PENETRATOR);
                    if (jets.isEmpty() && bombs.isEmpty()) done[0] = true;
                    if (k0[0]++ % 4 == 0) for (var j : jets) report.add(String.format("[info]   bomber at %.0f,%.0f,%.0f hp %.0f", j.getX() - p.getX(), j.getY() - p.getY(), j.getZ() - p.getZ(), j.getHealth()));
                });
            }
            server(sp, s -> {
                var l = s.overworld();
                ServerPlayer p = player(s);
                int shaft = 0, crater = 0;
                for (int dy = -17; dy < 0; dy++) for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                    if (l.getBlockState(new net.minecraft.core.BlockPos(o[0] + dx, o[1] + dy, o[2] + dz)).isAir()) { shaft++; if (dy >= -2) crater++; }
                report.add("[info] bomber " + (flak ? "vs 3 Mk III flak turrets" : "undefended") + ": sent " + com.heliosphere.hostiles.arsenal.Underground.bombersSent + ", fails " + com.heliosphere.hostiles.arsenal.Underground.bombFails + ", bombs dropped " + (com.heliosphere.hostiles.arsenal.Underground.bombsDropped - before[0])
                        + ", shot down by flak " + (com.heliosphere.planets.defense.mk.Incoming.shotDown - before[1]) + ", air blocks between the surface and the room " + shaft
                        + " (crater " + crater + "), player health " + (int) p.getHealth() + "/2000, all gone " + done[0]);
                p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20);
                p.setHealth(20);
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            });
        }
    }

    /** The food expansion: crops grow and drop, the planter, heat, cooking in the wok by choosing the dish, machines, buffs, tools, seeds. */
    private void cuisine(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 16400 140 16400");
        ctx.waitTicks(60);
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            l.setDayTime(6000);
            o[0] = p.getBlockX(); o[2] = p.getBlockZ();
            o[1] = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o[0], o[2]);
            var C = com.heliosphere.foods.cuisine.Cuisine.class;
            com.heliosphere.core.machine.MachineType.ensureLoaded();
            StringBuilder counts = new StringBuilder();
            for (String m : new String[]{"grain_mill", "juicer", "fermenter", "cooking_pot", "steamer", "wok", "oven"})
                counts.append(' ').append(m).append(' ').append(com.heliosphere.core.machine.MachineType.get(m).recipes().size());
            report.add("[info] cuisine: crops " + com.heliosphere.foods.cuisine.Cuisine.CROPS.size() + ", dishes " + com.heliosphere.foods.cuisine.Cuisine.DISHES.size()
                    + ", ingredients " + com.heliosphere.foods.cuisine.Cuisine.INGREDIENTS.size() + ", tools " + com.heliosphere.foods.cuisine.Cuisine.TOOLS.size() + ", recipes:" + counts);
            // a field: every crop in its own column, four rows = the four ages, farmland with water under it
            var crops = new java.util.ArrayList<>(com.heliosphere.foods.cuisine.Cuisine.CROPS.values());
            for (int i = -2; i <= crops.size() * 1 + 2; i++) for (int j = -3; j <= 12; j++) for (int h = 0; h < 6; h++)
                l.setBlock(new net.minecraft.core.BlockPos(o[0] + i, o[1] + h, o[2] + j), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            for (int i = 0; i < crops.size(); i++) for (int age = 0; age < 4; age++) {
                var soil = new net.minecraft.core.BlockPos(o[0] + i, o[1] - 1, o[2] + age * 2);
                l.setBlock(soil, net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7), 2);
                l.setBlock(soil.north(), net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2);
                l.setBlock(soil.above(), crops.get(i).defaultBlockState().setValue(com.heliosphere.foods.cuisine.CuisineCropBlock.AGE, age), 2);
            }
            // drops of a mature crop of each kind
            int produce = 0, seeds = 0, kinds = 0;
            for (int i = 0; i < crops.size(); i++) {
                var pos = new net.minecraft.core.BlockPos(o[0] + i, o[1], o[2] + 6);
                var drops = net.minecraft.world.level.block.Block.getDrops(l.getBlockState(pos), l, pos, null);
                boolean got = false;
                for (var d : drops) {
                    if (d.is(com.heliosphere.foods.cuisine.Cuisine.PRODUCE.get(crops.get(i).id))) { produce += d.getCount(); got = true; }
                    if (d.is(com.heliosphere.foods.cuisine.Cuisine.SEEDS.get(crops.get(i).id))) seeds += d.getCount();
                }
                if (got) kinds++;
            }
            report.add("[info] cuisine: mature crops drop produce " + kinds + "/" + crops.size() + " kinds, " + produce + " produce and " + seeds + " seeds in all");
            // growth by random ticks on watered farmland, and on a powered planter
            var young = new net.minecraft.core.BlockPos(o[0], o[1], o[2]);
            for (int k = 0; k < 400; k++) l.getBlockState(young).randomTick(l, young, l.random);
            var planter = new net.minecraft.core.BlockPos(o[0] + 3, o[1] - 1, o[2] + 10);
            l.setBlock(planter, com.heliosphere.foods.cuisine.Cuisine.HYDROPONIC_PLANTER.defaultBlockState(), 3);
            if (l.getBlockEntity(planter) instanceof com.heliosphere.foods.cuisine.HydroponicPlanterBlockEntity pe) pe.setEnergy(4000);
            l.setBlock(planter.above(), net.minecraft.world.level.block.Blocks.WHEAT.defaultBlockState(), 3);
            l.setBlock(planter.east(), com.heliosphere.foods.cuisine.Cuisine.HYDROPONIC_PLANTER.defaultBlockState(), 3);
            l.setBlock(planter.east().above(), crops.get(0).defaultBlockState(), 3);
            report.add("[info] cuisine: after 400 random ticks the age-0 " + crops.get(0).id + " is age " + l.getBlockState(young).getValue(com.heliosphere.foods.cuisine.CuisineCropBlock.AGE)
                    + "; wheat on a planter survives " + l.getBlockState(planter.above()).is(net.minecraft.world.level.block.Blocks.WHEAT) + ", our crop on a planter survives " + l.getBlockState(planter.east().above()).is(crops.get(0)));
            // cookware lineup: wok on stone (no heat), wok on a lit campfire, pot on a powered stove, steamer on magma; oven, mill, juicer, fermenter powered
            String[] row = {"wok", "wok", "cooking_pot", "steamer", "oven", "grain_mill", "juicer", "fermenter"};
            net.minecraft.world.level.block.state.BlockState[] under = {net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), net.minecraft.world.level.block.Blocks.CAMPFIRE.defaultBlockState(),
                    com.heliosphere.foods.cuisine.Cuisine.INDUCTION_STOVE.defaultBlockState(), net.minecraft.world.level.block.Blocks.MAGMA_BLOCK.defaultBlockState(),
                    net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()};
            for (int k = 0; k < row.length; k++) {
                var pos = new net.minecraft.core.BlockPos(o[0] + k * 2, o[1] + 1, o[2] - 3);
                l.setBlock(pos.below(), under[k], 3);
                l.setBlock(pos, com.heliosphere.foods.cuisine.Cuisine.COOKWARE.get(row[k]).defaultBlockState(), 3);
                if (l.getBlockEntity(pos.below()) instanceof com.heliosphere.foods.cuisine.InductionStoveBlockEntity se) se.setEnergy(4000);
                if (l.getBlockEntity(pos) instanceof com.heliosphere.core.machine.MachineBlockEntity be) be.setEnergy(be.capacity());
            }
            // ingredients: tomato egg in the burning wok, tofu in the pot, soy milk in the juicer, potatoes in the mill, a sweet potato in the oven
            java.util.function.BiConsumer<Integer, Object[]> fill = (k, items) -> {
                var be = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + k * 2, o[1] + 1, o[2] - 3));
                for (int i = 0; i < items.length; i += 2) be.setItem(i / 2, new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike) items[i], (Integer) items[i + 1]));
            };
            fill.accept(0, new Object[]{com.heliosphere.foods.cuisine.Cuisine.PRODUCE.get("tomato"), 2, net.minecraft.world.item.Items.EGG, 2});
            fill.accept(1, new Object[]{com.heliosphere.foods.cuisine.Cuisine.PRODUCE.get("tomato"), 2, net.minecraft.world.item.Items.EGG, 2});
            fill.accept(2, new Object[]{com.heliosphere.foods.cuisine.Cuisine.PRODUCE.get("soybean"), 3});
            fill.accept(4, new Object[]{com.heliosphere.foods.cuisine.Cuisine.PRODUCE.get("sweet_potato"), 1});
            fill.accept(5, new Object[]{net.minecraft.world.item.Items.POTATO, 4});
            fill.accept(6, new Object[]{com.heliosphere.foods.cuisine.Cuisine.PRODUCE.get("soybean"), 2, net.minecraft.world.item.Items.GLASS_BOTTLE, 1});
            // gated machines: choose the recipe like a click in the list
            String[][] choose = {{"0", "tomato_egg"}, {"1", "tomato_egg"}, {"2", "tofu"}, {"4", "roasted_sweet_potato"}, {"6", "soy_milk"}};
            for (String[] c : choose) {
                int k = Integer.parseInt(c[0]);
                var be = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + k * 2, o[1] + 1, o[2] - 3));
                var list = be.type().recipes();
                for (int i = 0; i < list.size(); i++)
                    if (list.get(i).outputs.get(0).stack().is(com.heliosphere.foods.cuisine.Cuisine.item("heliosphere:" + c[1]))) {
                        ((com.heliosphere.core.machine.Startable) be).heliosphere$arm(true);
                        ((com.heliosphere.core.machine.Startable) be).heliosphere$lock(com.heliosphere.core.machine.Startable.CHOSEN + i);
                        break;
                    }
            }
            p.teleportTo(o[0] + 7.5, o[1] + 4, o[2] - 9.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        look(ctx, 0, 30);
        ctx.waitTicks(30);
        shot(ctx, "cuisine_cookware");
        for (int k = 0; k < 30; k++) {
            ctx.waitTicks(10);
            server(sp, s -> {
                var l = s.overworld();
                for (int i = 0; i < 8; i++) if (l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + i * 2, o[1] + 1, o[2] - 3)) instanceof com.heliosphere.core.machine.MachineBlockEntity be && i >= 4) be.setEnergy(be.capacity());
            });
        }
        server(sp, s -> {
            var l = s.overworld();
            String[] row = {"wok on stone", "wok on a campfire", "pot on a powered stove", "steamer on magma", "oven", "mill", "juicer", "fermenter"};
            for (int k = 0; k < row.length; k++) {
                var pos = new net.minecraft.core.BlockPos(o[0] + k * 2, o[1] + 1, o[2] - 3);
                if (!(l.getBlockEntity(pos) instanceof com.heliosphere.core.machine.MachineBlockEntity be)) { report.add("[info] cuisine: " + row[k] + " has no machine"); continue; }
                StringBuilder b = new StringBuilder();
                for (int i = be.type().inputs; i < be.getContainerSize(); i++) if (!be.getItem(i).isEmpty()) b.append(' ').append(be.getItem(i));
                report.add("[info] cuisine: " + row[k] + " 15 s: condition " + be.conditionKey() + ", lit " + l.getBlockState(pos).getValue(com.heliosphere.core.machine.MachineBlock.LIT) + ", out" + b);
            }
            ServerPlayer p = player(s);
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.getFoodData().setFoodLevel(4);
            var mapo = new net.minecraft.world.item.ItemStack(com.heliosphere.foods.cuisine.Cuisine.DISHES.get("mapo_tofu"));
            var left = mapo.finishUsingItem(l, p);
            var tea = new net.minecraft.world.item.ItemStack(com.heliosphere.foods.cuisine.Cuisine.DISHES.get("green_tea"));
            var bottle = tea.finishUsingItem(l, p);
            StringBuilder fx = new StringBuilder();
            for (var e : p.getActiveEffects()) fx.append(' ').append(e.getEffect().getRegisteredName()).append(' ').append(e.getDuration() / 20).append('s');
            report.add("[info] cuisine: ate mapo tofu and drank green tea: hunger 4 -> " + p.getFoodData().getFoodLevel() + ", left " + left + " and " + bottle + ", effects" + fx
                    + ", can freeze " + p.canFreeze() + ", acid protected " + com.heliosphere.core.disaster.AcidMask.protectedBy(p));
            p.removeAllEffects();
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            var knife = new net.minecraft.world.item.ItemStack(com.heliosphere.foods.cuisine.Cuisine.TOOLS.get("kitchen_knife"));
            var rem = knife.getItem().getRecipeRemainder(knife);
            int seedsBefore = 0;
            for (var st : p.getInventory().getNonEquipmentItems()) seedsBefore += st.getCount();
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.heliosphere.foods.cuisine.Cuisine.SEED_PACKET, 2));
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            com.heliosphere.foods.cuisine.Cuisine.SEED_PACKET.use(l, p, net.minecraft.world.InteractionHand.MAIN_HAND);
            int after = 0;
            for (var st : p.getInventory().getNonEquipmentItems()) after += st.getCount();
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            int grassSeeds = 0;
            for (int k = 0; k < 400; k++) {
                var pos = new net.minecraft.core.BlockPos(o[0] - 1, o[1], o[2] + 12);
                l.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                l.setBlock(pos, net.minecraft.world.level.block.Blocks.SHORT_GRASS.defaultBlockState(), 2);
                for (var d : net.minecraft.world.level.block.Block.getDrops(l.getBlockState(pos), l, pos, null))
                    if (com.heliosphere.foods.cuisine.Cuisine.SEEDS.containsValue(d.getItem())) grassSeeds += d.getCount();
            }
            report.add("[info] cuisine: knife remainder damage " + rem.getDamageValue() + " (fresh 0); seed packet: items " + seedsBefore + " -> " + after + " (2 packets, one opened); 400 grass broken: " + grassSeeds + " crop seeds");
            p.getInventory().clearContent();
            int slot = 0;
            for (var d : com.heliosphere.foods.cuisine.Cuisine.DISHES.values()) { if (slot >= 36) break; p.getInventory().setItem(slot++, new net.minecraft.world.item.ItemStack(d)); }
            p.teleportTo(o[0] + 14.5, o[1] + 4, o[2] + 3.5);
        });
        look(ctx, 90, 35);
        ctx.waitTicks(20);
        shot(ctx, "cuisine_field");
        ctx.runOnClient(mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        ctx.waitTicks(10);
        shot(ctx, "cuisine_dishes");
        ctx.runOnClient(mc -> mc.setScreen(null));
        server(sp, s -> player(s).getInventory().clearContent());
    }

    /** The opening cinematic: one screenshot per scene, then it must close by itself. */
    private void intro(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        long[] t0 = new long[1];
        ctx.runOnClient(mc -> { mc.setScreen(new com.heliosphere.guide.client.IntroScreen()); t0[0] = net.minecraft.util.Util.getMillis(); });
        int[] at = {2, 8, 16, 24, 32, 40, 48, 56};
        for (int k = 0; k < at.length; k++) {
            int target = at[k];
            for (int guard = 0; guard < 2000; guard++) {
                long[] now = new long[1];
                ctx.runOnClient(mc -> now[0] = net.minecraft.util.Util.getMillis());
                if (now[0] - t0[0] >= target * 1000L) break;
                ctx.waitTick();
            }
            shot(ctx, "intro_" + String.format("%02d", target) + "s");
        }
        for (int guard = 0; guard < 4000; guard++) {
            boolean[] open = new boolean[1];
            ctx.runOnClient(mc -> open[0] = mc.screen instanceof com.heliosphere.guide.client.IntroScreen);
            if (!open[0]) break;
            ctx.waitTick();
        }
        ctx.runOnClient(mc -> report.add("[info] intro closed by itself after " + (net.minecraft.util.Util.getMillis() - t0[0]) / 1000 + " s, screen now " + (mc.screen == null ? "none" : mc.screen.getClass().getSimpleName())));
        ctx.runOnClient(mc -> { if (mc.screen instanceof com.heliosphere.guide.client.IntroScreen) mc.setScreen(null); });
    }

    /** The tunnel borer bores into a wall of stone with an iron vein, a lava pocket in its way: tunnel, bin, sealing. */
    private void borer(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        com.heliosphere.industry.borer.TunnelBorer[] b = new com.heliosphere.industry.borer.TunnelBorer[1];
        cmd(sp, "execute in minecraft:overworld run tp @p 16000 140 16000");
        ctx.waitTicks(60);
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            l.setDayTime(6000);
            o[0] = p.getBlockX(); o[2] = p.getBlockZ();
            o[1] = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o[0], o[2]);
            for (int dx = -4; dx <= 4; dx++) for (int dz = -2; dz <= 24; dz++) for (int dy = -1; dy <= 6; dy++) {
                var pos = new net.minecraft.core.BlockPos(o[0] + dx, o[1] + dy, o[2] + dz);
                var st = dy == -1 ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
                        : dz < 3 ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
                l.setBlock(pos, st, 2);
            }
            for (int k = 0; k < 4; k++) l.setBlock(new net.minecraft.core.BlockPos(o[0] + 3, o[1] + 1 + (k % 2), o[2] + 6 + k / 2), net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 2);
            l.setBlock(new net.minecraft.core.BlockPos(o[0] - 2, o[1] + 1, o[2] + 9), net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState(), 3);
            l.setBlock(new net.minecraft.core.BlockPos(o[0], o[1] + 1, o[2] + 11), net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState(), 2);
            b[0] = com.heliosphere.industry.borer.TunnelBorer.place(l, new net.minecraft.core.BlockPos(o[0], o[1], o[2] + 1), net.minecraft.core.Direction.SOUTH, p, false,
                    new net.minecraft.world.item.ItemStack(com.heliosphere.industry.borer.Borers.ITEM));
            report.add("[info] borer placed " + (b[0] != null) + " at " + (b[0] == null ? "-" : b[0].blockPosition()) + ", energy " + (b[0] == null ? 0 : b[0].energy()));
            p.teleportTo(o[0] + 0.5, o[1] + 4, o[2] - 4.5);
        });
        look(ctx, 0, 25);
        ctx.waitTicks(20);
        shot(ctx, "borer_outside");
        for (int k = 0; k < 14; k++) {
            server(sp, s -> { if (b[0] != null && !b[0].busy()) b[0].stepNow(0); });
            ctx.waitTicks(30);
        }
        server(sp, s -> {
            var l = s.overworld();
            var m = b[0];
            if (m == null) return;
            int lava = 0, air = 0;
            for (int dz = 3; dz < 3 + m.dug(); dz++) for (int dx = -1; dx <= 1; dx++) for (int dy = 0; dy < 3; dy++)
                if (l.getBlockState(new net.minecraft.core.BlockPos(o[0] + dx, o[1] + dy, o[2] + dz)).isAir()) air++;
            for (int dz = 3; dz < 15; dz++) for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 3; dy++)
                if (l.getFluidState(new net.minecraft.core.BlockPos(o[0] + dx, o[1] + dy, o[2] + dz)).is(net.minecraft.tags.FluidTags.LAVA)) lava++;
            report.add("[info] borer after 14 steps: dug " + m.dug() + ", status " + m.statusKey() + ", energy " + m.energy() + ", at " + m.blockPosition() + ", ores " + m.ores()
                    + ", bin items " + m.itemsInBin() + " (raw iron " + m.countInBin(net.minecraft.world.item.Items.RAW_IRON) + ", diamonds " + m.countInBin(net.minecraft.world.item.Items.DIAMOND)
                    + ", cobblestone " + m.countInBin(net.minecraft.world.item.Items.COBBLESTONE) + "), air in bored tunnel " + air + ", lava left near the tunnel " + lava);
            ServerPlayer p = player(s);
            m.board(p);
        });
        ctx.waitTicks(20);
        look(ctx, 0, 5);
        shot(ctx, "borer_cockpit");
        server(sp, s -> { ServerPlayer p = player(s); p.stopRiding(); report.add("[info] borer: rode it, then got out at " + p.blockPosition()); });
    }

    /** The bio capsule: a stranger cannot take a player, whiteflame1 can; the captive only watches; letting out frees them. */
    private void capsule(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        double[] o = new double[3];
        net.minecraft.world.item.ItemStack[] capsule = new net.minecraft.world.item.ItemStack[1];
        cmd(sp, "execute in minecraft:overworld run tp @p 15200 140 15200");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            l.setDayTime(6000);
            o[0] = p.getX(); o[1] = p.getY(); o[2] = p.getZ();
            var stranger = net.fabricmc.fabric.api.entity.FakePlayer.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "someone_else"));
            var keeper = net.fabricmc.fabric.api.entity.FakePlayer.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "whiteflame1"));
            keeper.snapTo(p.getX() + 2, p.getY(), p.getZ(), 90, 0);
            var item = (com.heliosphere.industry.habitat.BioCapsuleItem) com.heliosphere.industry.habitat.Habitat.CAPSULE;
            var a = new net.minecraft.world.item.ItemStack(item);
            stranger.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, a);
            var r1 = item.interactLivingEntity(a, stranger, p, net.minecraft.world.InteractionHand.MAIN_HAND);
            report.add("[info] capsule: a stranger tries to take the player: " + r1 + ", taken " + com.heliosphere.industry.habitat.Containment.captive(p) + ", mode " + p.gameMode().getName());
            var b = new net.minecraft.world.item.ItemStack(item);
            keeper.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, b);
            var r2 = item.interactLivingEntity(b, keeper, p, net.minecraft.world.InteractionHand.MAIN_HAND);
            capsule[0] = keeper.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND);
            report.add("[info] capsule: whiteflame1 takes the player: " + r2 + ", taken " + com.heliosphere.industry.habitat.Containment.captive(p) + ", mode " + p.gameMode().getName()
                    + ", fly speed " + p.getAbilities().getFlyingSpeed() + ", capsule full " + com.heliosphere.industry.habitat.BioCapsuleItem.full(capsule[0]));
        });
        ctx.waitTicks(20);
        server(sp, s -> player(s).teleportTo(o[0] + 30, o[1] + 10, o[2]));      // try to get away
        ctx.waitTicks(20);
        server(sp, s -> {
            ServerPlayer p = player(s);
            report.add("[info] capsule: teleported 30 blocks away, 1 s later the captive is " + String.format("%.1f", Math.sqrt(p.distanceToSqr(o[0] + 2, o[1] + 1, o[2]))) + " blocks from the capsule, spectator " + p.isSpectator());
        });
        look(ctx, 0, 20);
        shot(ctx, "capsule_captive_view");
        server(sp, s -> {
            ServerPlayer p = player(s);
            boolean freed = com.heliosphere.industry.habitat.Containment.release(capsule[0], s.overworld(), new net.minecraft.world.phys.Vec3(o[0], o[1], o[2] + 3));
            report.add("[info] capsule: let out: " + freed + ", taken " + com.heliosphere.industry.habitat.Containment.captive(p) + ", mode " + p.gameMode().getName()
                    + ", fly speed " + p.getAbilities().getFlyingSpeed() + ", at " + String.format("%.1f %.1f %.1f", p.getX() - o[0], p.getY() - o[1], p.getZ() - o[2]));
        });
        cmd(sp, "gamemode creative @a");
    }

    /**
     * Starch from CO2: the reactor makes starch from a CO2 canister and a water bucket; the synthesizer, told which dish
     * by a click in its recipe list, makes starch-made bread from starch alone, feeding one shank less.
     */
    private void starch(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 14800 140 14800");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            l.setDayTime(6000);
            var pos = p.blockPosition().offset(2, 0, 0);
            o[0] = pos.getX(); o[1] = pos.getY(); o[2] = pos.getZ();
            for (int dx = -1; dx <= 6; dx++) { l.setBlock(pos.offset(dx, -1, 0), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
                for (int dy = 0; dy < 6; dy++) l.setBlock(pos.offset(dx, dy, 0), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); }
            l.setBlock(pos, com.heliosphere.industry.kitchen.Starch.REACTOR_BLOCK.defaultBlockState(), 3);
            var be = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(pos);
            be.setEnergy(be.capacity());
            be.setItem(0, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("canister_co2"), 2));
            be.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));
            var air = pos.offset(4, 0, 0);                        // a second reactor with only a water bucket: open-air capture
            l.setBlock(air, com.heliosphere.industry.kitchen.Starch.REACTOR_BLOCK.defaultBlockState(), 3);
            var be2 = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(air);
            be2.setEnergy(be2.capacity());
            be2.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));
            p.openMenu(be);
            com.heliosphere.core.machine.MachineType.ensureLoaded();
            report.add("[info] starch reactor recipes " + com.heliosphere.industry.kitchen.Starch.REACTOR.recipes().size() + ", synthesizer recipes "
                    + com.heliosphere.industry.kitchen.Kitchen.SYNTHESIZER.recipes().size());
        });
        ctx.waitTicks(30);
        shot(ctx, "starch_reactor");
        for (int k = 0; k < 52; k++) {
            ctx.waitTicks(10);
            server(sp, s -> { for (int dx : new int[]{0, 4}) { var be = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0] + dx, o[1], o[2])); be.setEnergy(be.capacity()); } });
        }
        server(sp, s -> {
            for (int dx : new int[]{0, 4}) {
                var be = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0] + dx, o[1], o[2]));
                StringBuilder b = new StringBuilder();
                for (int k = 0; k < be.getContainerSize(); k++) if (!be.getItem(k).isEmpty()) b.append(" [").append(k).append("] ").append(be.getItem(k));
                report.add("[info] starch reactor " + (dx == 0 ? "with CO2 canisters and a water bucket" : "with only a water bucket (open air)") + ", 26 s:" + b);
            }
        });
        ctx.runOnClient(mc -> mc.setScreen(null));
        // the synthesizer: 20 starch, the starch-made bread chosen in its list
        int[] breadIndex = {-1};
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            var pos = new net.minecraft.core.BlockPos(o[0] + 2, o[1], o[2]);
            l.setBlock(pos, com.heliosphere.industry.kitchen.Kitchen.BLOCK.defaultBlockState(), 3);
            var be = (com.heliosphere.core.machine.MachineBlockEntity) l.getBlockEntity(pos);
            be.setEnergy(be.capacity());
            be.setItem(0, new net.minecraft.world.item.ItemStack(com.heliosphere.industry.kitchen.Starch.STARCH, 20));
            var list = com.heliosphere.industry.kitchen.Kitchen.SYNTHESIZER.recipes();
            for (int i = 0; i < list.size(); i++)
                if (list.get(i).outputs.get(0).stack().is(net.minecraft.world.item.Items.BREAD) && list.get(i).inputs.size() == 1) breadIndex[0] = i;
            p.openMenu(be);
        });
        ctx.waitTicks(40);
        server(sp, s -> {
            var be = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0] + 2, o[1], o[2]));
            report.add("[info] synthesizer with 20 starch, nothing chosen, 2 s: starch left " + be.getItem(0).getCount() + ", output " + be.getItem(6));
        });
        ctx.runOnClient(mc -> { if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> cs) mc.gameMode.handleInventoryButtonClick(cs.getMenu().containerId, com.heliosphere.core.machine.Startable.FIRST_RECIPE + breadIndex[0]); });
        ctx.waitTicks(20);
        shot(ctx, "starch_synthesizer");
        for (int k = 0; k < 30; k++) {
            ctx.waitTicks(10);
            server(sp, s -> { var be = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0] + 2, o[1], o[2])); be.setEnergy(be.capacity()); });
        }
        server(sp, s -> {
            var be = (com.heliosphere.core.machine.MachineBlockEntity) s.overworld().getBlockEntity(new net.minecraft.core.BlockPos(o[0] + 2, o[1], o[2]));
            var out = be.getItem(6);
            var food = out.get(net.minecraft.core.component.DataComponents.FOOD);
            report.add("[info] bread chosen (entry " + breadIndex[0] + "), 15 s: starch left " + be.getItem(0).getCount() + ", output " + out + " named '" + out.getHoverName().getString()
                    + "', food " + (food == null ? "-" : food.nutrition() + "/" + food.saturation()) + " (real bread 5/6.0), armed " + ((com.heliosphere.core.machine.Startable) be).heliosphere$armed());
            ServerPlayer p = player(s);
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.getFoodData().setFoodLevel(4);
            out.copyWithCount(1).finishUsingItem(s.overworld(), p);
            report.add("[info] eating one starch-made bread: hunger 4 -> " + p.getFoodData().getFoodLevel());
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        });
        ctx.runOnClient(mc -> mc.setScreen(null));
    }

    /**
     * A launcher told to intercept nuclear missiles only: drones overhead do not draw its fire, the machines' missile
     * does. A second launcher beside it, on everything, shoots the drones.
     */
    private void samNuke(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        java.util.UUID[] ids = new java.util.UUID[2];
        cmd(sp, "execute in minecraft:overworld run tp @p 14400 140 14400");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            var l = s.overworld();
            l.setDayTime(312L * 24000 + 6000);
            ServerPlayer p = player(s);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 12000, 4));
            o[0] = p.getBlockX(); o[2] = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o[0], o[2]);
            o[1] = g;
            for (int dx = -16; dx <= 16; dx++) for (int dz = -16; dz <= 16; dz++) for (int dy = 0; dy < 25; dy++)
                l.setBlock(new net.minecraft.core.BlockPos(o[0] + dx, g + dy, o[2] + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, new net.minecraft.core.BlockPos(o[0] - 8, g, o[2]), p, null);
            var nukes = sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, new net.minecraft.core.BlockPos(o[0] + 6, g, o[2]), p, null);
            nukes.setIntercept(com.heliosphere.planets.defense.sam.InterceptMode.NUKES);
            ids[0] = nukes.getUUID();
            var bat = new net.minecraft.core.BlockPos(o[0], g, o[2] + 6);
            l.setBlock(bat, com.heliosphere.planets.defense.sam.SamSites.BATTERY.defaultBlockState(), 3);
            com.heliosphere.planets.defense.sam.SamSites.BATTERY.setPlacedBy(l, bat, l.getBlockState(bat), p, new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.sam.SamSites.BATTERY));
            p.teleportTo(o[0] + 0.5, g + 4, o[2] + 14.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
            String[] drones = {"plasma_drone", "hunter_drone", "missile_drone", "assault_drone"};
            for (int i = 0; i < drones.length; i++) {
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, drones[i], o[0] - 30 + i * 20, g + 35 + (i % 2) * 8, o[2] - 80, null);
                if (m != null) { m.setPersistenceRequired(); m.setNoAi(true); m.setNoGravity(true); }
            }
        });
        ctx.waitTicks(40);
        // the panel of the nuclear-only launcher
        server(sp, s -> { if (s.overworld().getEntity(ids[0]) instanceof com.heliosphere.planets.defense.sam.SamVehicle v) v.interact(player(s), net.minecraft.world.InteractionHand.MAIN_HAND); });
        ctx.waitTicks(20);
        shot(ctx, "sam_intercept_panel");
        ctx.runOnClient(mc -> { report.add("[info] sam panel screen: " + (mc.screen == null ? "none" : mc.screen.getClass().getSimpleName())); mc.setScreen(null); });
        ctx.waitTicks(260);
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            var v = (com.heliosphere.planets.defense.sam.SamVehicle) l.getEntity(ids[0]);
            report.add("[info] nuclear-only launcher, four drones overhead for 15 s: mode " + v.intercept() + ", rounds " + v.ammo() + ", drones alive "
                    + l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(200)).size() + ", missiles in the air "
                    + l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, p.getBoundingBox().inflate(300)).size());
            // a second launcher on everything
            var all = sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, new net.minecraft.core.BlockPos(o[0] + 12, o[1], o[2] + 4), p, null);
            ids[1] = all.getUUID();
            com.heliosphere.hostiles.fortress.Fortresses.testSilo(l, o[0] + 600, o[2], 12, 500);
        });
        ctx.waitTicks(360);
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            var v = (com.heliosphere.planets.defense.sam.SamVehicle) l.getEntity(ids[0]);
            var a = (com.heliosphere.planets.defense.sam.SamVehicle) l.getEntity(ids[1]);
            report.add("[info] 18 s after a second launcher on everything joined: nuclear-only rounds " + v.ammo() + ", the other's rounds " + a.ammo() + ", drones alive "
                    + l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, p.getBoundingBox().inflate(200)).size());
        });
        int down0 = com.heliosphere.planets.defense.sam.GuidedMissile.icbmsShotDown; String launched0 = com.heliosphere.hostiles.fortress.Fortresses.siloLaunches();
        for (int k = 0; k < 90 && com.heliosphere.planets.defense.sam.GuidedMissile.icbmsShotDown == down0; k++) {
            ctx.waitTicks(10);
            if (k % 4 == 0) server(sp, s -> {
                var l = s.overworld();
                StringBuilder b = new StringBuilder("[info] t" + l.getGameTime() % 100000 + ":");
                for (var m : l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, player(s).getBoundingBox().inflate(900)))
                    b.append(' ').append(m.spec()).append(String.format("@%.0f,%.0f,%.0f", m.getX() - o[0], m.getY(), m.getZ() - o[2]));
                for (var u : ids) if (l.getEntity(u) instanceof com.heliosphere.planets.defense.sam.SamVehicle sv) b.append(" | ").append(sv.intercept()).append(" rounds ").append(sv.ammo());
                report.add(b.toString());
            });
        }
        server(sp, s -> {
            var l = s.overworld();
            var v = (com.heliosphere.planets.defense.sam.SamVehicle) l.getEntity(ids[0]);
            var a = (com.heliosphere.planets.defense.sam.SamVehicle) l.getEntity(ids[1]);
            report.add("[info] silo launches " + launched0 + " -> " + com.heliosphere.hostiles.fortress.Fortresses.siloLaunches() + ", machine nukes shot down " + (com.heliosphere.planets.defense.sam.GuidedMissile.icbmsShotDown - down0)
                    + "; nuclear-only launcher rounds " + (v == null ? "gone" : v.ammo()) + ", the other's " + (a == null ? "gone" : a.ammo()));
        });
        cmd(sp, "gamemode creative @a");
        cmd(sp, "kill @e[type=!player]");
    }

    /** Sets an air-defence vehicle down facing north, fully charged; {@code ammo} null for a full magazine. */
    private static com.heliosphere.planets.defense.sam.SamVehicle sam(net.minecraft.server.level.ServerLevel l, com.heliosphere.planets.defense.sam.SamKind k, net.minecraft.core.BlockPos at, ServerPlayer owner, Integer ammo) {
        var t = new net.minecraft.nbt.CompoundTag();
        if (ammo != null) t.putInt("sam_ammo", ammo);
        var v = com.heliosphere.planets.defense.sam.SamVehicle.place(l, k, net.minecraft.world.phys.Vec3.atBottomCenterOf(at), 180f, owner == null ? null : owner.getUUID(), t, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        v.setEnergy(v.capacity());
        return v;
    }

    private static com.heliosphere.planets.defense.sam.SamVehicle samNear(net.minecraft.server.level.ServerLevel l, com.heliosphere.planets.defense.sam.SamKind k, int x, int y, int z) {
        for (var v : l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.SamVehicle.class, new net.minecraft.world.phys.AABB(x - 64, y - 16, z - 64, x + 64, y + 16, z + 64)))
            if (v.kind() == k) return v;
        return null;
    }

    private static String fields(Object o) {
        if (o == null) return "-";
        StringBuilder b = new StringBuilder();
        for (String n : new String[]{"ticks", "failure", "failTick", "vy", "vx", "staged"}) {
            try { var f = o.getClass().getDeclaredField(n); f.setAccessible(true); b.append(n).append('=').append(f.get(o)).append(' '); }
            catch (ReflectiveOperationException e) { b.append(n).append("=? "); }
        }
        return b.toString();
    }

    /** An empty launcher next to a powered battery rearms from an ammo crate the player loads by hand. */
    private void ammo(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 2600 140 2600");
        ctx.waitTicks(60);
        sp.getClientWorld().waitForChunksRender();
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0 + 8);
            for (int dx = -10; dx <= 10; dx++) for (int dz = -2; dz <= 16; dz++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                for (int dy = 0; dy < 8; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
            o[0] = x0; o[1] = g; o[2] = z0;
            var launcher = new net.minecraft.core.BlockPos(x0 + 4, g, z0 + 10);
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, launcher, p, 0).setEnergy(0);
            var bat = new net.minecraft.core.BlockPos(x0 - 4, g, z0 + 6);
            l.setBlock(bat, com.heliosphere.planets.defense.sam.SamSites.BATTERY.defaultBlockState(), 3);
            com.heliosphere.planets.defense.sam.SamSites.BATTERY.setPlacedBy(l, bat, l.getBlockState(bat), p, new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.sam.SamSites.BATTERY));
            var crate = new net.minecraft.core.BlockPos(x0, g, z0 + 5);
            l.setBlock(crate, com.heliosphere.planets.defense.sam.SamSites.CRATE.defaultBlockState(), 3);
            // the player loads it by hand: right-click with six Buk rounds and two IRIS-T rounds
            for (var spec : new Object[][]{{"missile_9m317ma", 6}, {"missile_iris_t_sl", 2}}) {
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get((String) spec[0]), (Integer) spec[1]));
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(crate), net.minecraft.core.Direction.UP, crate, false);
                var r = p.gameMode.useItemOn(p, l, p.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                report.add("[info] loaded " + spec[0] + ": " + r + " hand now " + p.getMainHandItem().getCount());
            }
            p.teleportTo(x0 + 0.5, g + 2.5, z0 - 3.5);
        });
        look(ctx, 0, 22);
        ctx.waitTicks(20);
        shot(ctx, "ammo_crate_field");
        ctx.waitTicks(400);
        server(sp, s -> {
            var l = s.overworld();
            var be = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, o[0], o[1], o[2]);
            var crate = (com.heliosphere.planets.defense.sam.AmmoCrateBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0], o[1], o[2] + 5));
            report.add("[info] after 20 s: launcher ammo " + be.ammo() + "/6, crate buk " + crate.count("buk") + " iris " + crate.count("iris") + " total " + crate.total());
            ServerPlayer p = player(s);
            p.teleportTo(o[0] + 0.5, o[1] + 1.4, o[2] + 2.6);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
            var pos = new net.minecraft.core.BlockPos(o[0], o[1], o[2] + 5);
            l.getBlockState(pos).useWithoutItem(l, p, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
        });
        look(ctx, 0, 35);
        ctx.waitTicks(10);
        shot(ctx, "ammo_crate_close");
    }

    /** A Buk battery against two drones, a zombie and a walking machine: only the drones, one missile each at a time. */
    private void airdef(ClientGameTestContext ctx, TestSingleplayerContext sp, String system) {
        int[] o = new int[3];
        java.util.List<java.util.UUID> ids = new java.util.ArrayList<>();
        int base = system.equals("buk") ? 3200 : system.equals("samp") ? 3800 : 4400;
        cmd(sp, "execute in minecraft:overworld run tp @p " + base + " 140 " + base);
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            for (int dx = -24; dx <= 24; dx++) for (int dz = -40; dz <= 16; dz++) {           // a wide clearing: trees must not hide the targets
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                for (int dy = 0; dy < 30; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            o[0] = x0; o[1] = g; o[2] = z0;
            var radarKind = system.equals("buk") ? com.heliosphere.planets.defense.sam.SamKind.BUK_TADS : system.equals("samp") ? com.heliosphere.planets.defense.sam.SamKind.SAMP_TADS : com.heliosphere.planets.defense.sam.SamKind.IRIS_TADS;
            var telKind = system.equals("buk") ? com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR : system.equals("samp") ? com.heliosphere.planets.defense.sam.SamKind.SAMP_TEL : com.heliosphere.planets.defense.sam.SamKind.IRIS_TEL;
            sam(l, radarKind, new net.minecraft.core.BlockPos(x0 - 6, g, z0), p, null);
            sam(l, telKind, new net.minecraft.core.BlockPos(x0 + 6, g, z0), p, null);
            var bat = new net.minecraft.core.BlockPos(x0, g, z0 + 6);
            l.setBlock(bat, com.heliosphere.planets.defense.sam.SamSites.BATTERY.defaultBlockState(), 3);
            com.heliosphere.planets.defense.sam.SamSites.BATTERY.setPlacedBy(l, bat, l.getBlockState(bat), p, new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.sam.SamSites.BATTERY));
            // the targets, 60-80 blocks north: two drones in the air, a zombie and a walker on the ground
            for (String id : new String[]{"patrol_drone", "assault_drone", "security_walker"}) {
                double y = id.endsWith("drone") ? g + 45 : g + 1;
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, id, x0 + (ids.size() - 1) * 10, y, z0 - 70, null);
                if (m != null) { m.setNoAi(true); m.setPersistenceRequired(); ids.add(m.getUUID()); }
            }
            var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            z.setPos(x0 + 20, l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0 + 20, z0 - 60), z0 - 60);
            z.setNoAi(true); z.setPersistenceRequired(); l.addFreshEntity(z); ids.add(z.getUUID());
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                l.setBlock(new net.minecraft.core.BlockPos(x0 + 20 + dx, (int) z.getY() + 3, z0 - 60 + dz), net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState(), 3);   // daylight shade
            p.teleportTo(x0 + 0.5, g + 6, z0 + 14.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        look(ctx, 180, 0);
        int maxPerTarget = 0, launched = 0;
        java.util.Set<java.util.UUID> missiles = new java.util.HashSet<>();
        for (int i = 0; i < 80; i++) {
            ctx.waitTicks(5);
            int[] mx = new int[1];
            server(sp, s -> {
                var l = s.overworld();
                java.util.Map<java.util.UUID, Integer> per = new java.util.HashMap<>();
                for (var m : l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, new net.minecraft.world.phys.AABB(o[0] - 300, o[1] - 50, o[2] - 300, o[0] + 300, o[1] + 300, o[2] + 300))) {
                    missiles.add(m.getUUID());
                    if (m.target() != null) per.merge(m.target(), 1, Integer::sum);
                }
                for (int v : per.values()) mx[0] = Math.max(mx[0], v);
            });
            maxPerTarget = Math.max(maxPerTarget, mx[0]);
            if (i == 6) shot(ctx, "airdef_" + system + "_launch");
        }
        int maxPer = maxPerTarget;
        server(sp, s -> {
            var l = s.overworld();
            StringBuilder b = new StringBuilder();
            for (var id : ids) {
                var e = l.getEntity(id);
                b.append(e == null ? "gone" : e.getType().toShortString() + " " + (e.isAlive() ? "alive " + (int) ((net.minecraft.world.entity.LivingEntity) e).getHealth() : "dead")).append("; ");
            }
            report.add("[info] airdef " + system + ": missiles fired " + missiles.size() + ", most at one target at once " + maxPer + " | " + b);
        });
        shot(ctx, "airdef_" + system + "_after");
    }

    /** Manual operation: the panel, boarding, target boxes, R/F, driving off and deploying again, the wrench. */
    private void operate(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 5000 140 5000");
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            for (int dx = -16; dx <= 16; dx++) for (int dz = -24; dz <= 16; dz++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                for (int dy = 0; dy < 10; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
            o[0] = x0; o[1] = g; o[2] = z0;
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, new net.minecraft.core.BlockPos(x0 - 8, g, z0), p, null);
            var tel = sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, new net.minecraft.core.BlockPos(x0 + 4, g, z0), p, null);
            var bat = new net.minecraft.core.BlockPos(x0 - 2, g, z0 + 8);
            l.setBlock(bat, com.heliosphere.planets.defense.sam.SamSites.BATTERY.defaultBlockState(), 3);
            com.heliosphere.planets.defense.sam.SamSites.BATTERY.setPlacedBy(l, bat, l.getBlockState(bat), p, new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.sam.SamSites.BATTERY));
            tel.setManual(true);
            for (String id : new String[]{"patrol_drone", "assault_drone"}) {
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, id, x0 + (id.startsWith("p") ? -15 : 15), g + 40, z0 - 60, null);
                if (m != null) { m.setNoAi(true); m.setPersistenceRequired(); }
            }
            // the control panel, as a right-click would open it
            p.teleportTo(x0 + 4.5, g + 1, z0 + 6.5);
            tel.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
        });
        ctx.waitTicks(30);
        shot(ctx, "operate_panel");
        ctx.runOnClient(mc -> mc.setScreen(null));
        server(sp, s -> com.heliosphere.planets.defense.sam.SamOperation.board(player(s), samNear(s.overworld(), com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, o[0], o[1], o[2])));
        ctx.waitTicks(40);
        look(ctx, 180, -25);
        ctx.waitTicks(10);
        shot(ctx, "operate_boxes");
        ctx.runOnClient(mc -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new com.heliosphere.planets.defense.sam.SamNet.Action(com.heliosphere.planets.defense.sam.SamNet.NEXT, 0)));
        ctx.waitTicks(5);
        ctx.runOnClient(mc -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new com.heliosphere.planets.defense.sam.SamNet.Action(com.heliosphere.planets.defense.sam.SamNet.FIRE, 0)));
        ctx.waitTicks(30);
        shot(ctx, "operate_fired");
        ctx.waitTicks(100);
        server(sp, s -> {
            var l = s.overworld();
            var be = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, o[0], o[1], o[2]);
            int drones = l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, new net.minecraft.world.phys.AABB(o[0] - 60, o[1], o[2] - 120, o[0] + 60, o[1] + 80, o[2] + 20)).size();
            report.add("[info] operate: manual " + be.manual() + " ammo " + be.ammo() + "/6, drones left " + drones + ", vehicle " + player(s).getVehicle());
        });
        // drive off
        ctx.runOnClient(mc -> mc.options.keyUp.setDown(true));
        ctx.waitTicks(60);
        server(sp, s -> report.add("[info] driving: vehicle " + player(s).getVehicle() + " moved " + String.format("%.1f", player(s).getVehicle() == null ? -1 : player(s).getVehicle().position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(new net.minecraft.core.BlockPos(o[0] + 4, o[1], o[2]))))));
        look(ctx, 180, 20);
        shot(ctx, "operate_drive");
        ctx.runOnClient(mc -> mc.options.keyUp.setDown(false));
        ctx.waitTicks(80);
        server(sp, s -> {
            var l = s.overworld();
            var v = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, o[0], o[1], o[2]);
            String where = v == null ? "none" : String.format("%.1f %.1f %.1f on ground %s", v.getX(), v.getY(), v.getZ(), v.onGround()) + " manual " + v.manual() + " ammo " + v.ammo() + " driving " + v.driving();
            int found = v == null ? 0 : 1;
            report.add("[info] deployed again: " + found + " at " + where + ", player vehicle " + player(s).getVehicle());
        });
        shot(ctx, "operate_deployed");
        // the wrench packs the radar up
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            p.stopRiding();
            var l = s.overworld();
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("sam_wrench")));
            var radar = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, o[0], o[1], o[2]);
            var r = radar.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            int n = 0; for (var st : p.getInventory().getNonEquipmentItems()) if (st.getItem() == com.heliosphere.planets.defense.sam.SamSites.VEHICLE_ITEMS.get(com.heliosphere.planets.defense.sam.SamKind.BUK_TADS)) n += st.getCount();
            report.add("[info] wrench: " + r + ", radar removed " + radar.isRemoved() + ", wrench carries " + com.heliosphere.planets.defense.sam.SamWrenchItem.stored(p.getMainHandItem()) + ", radar items in inventory " + n);
        });
        cmd(sp, "gamemode creative @a");
    }



    /** The flight aboard: boarded through the cabin, the countdown started, the ascent seen from the walkable cabin. */
    private void ride(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        cmd(sp, "execute in minecraft:overworld run tp @p 300 120 300");
        ctx.waitTicks(40);
        sp.getClientWorld().waitForChunksRender();
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            int x = p.getBlockX() + 12, z = p.getBlockZ();
            int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            for (int dx = -9; dx <= 9; dx++) for (int dz = -9; dz <= 9; dz++) {           // a clear pad with a console
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + dx, y - 1, z + dz), Math.abs(dx) <= 2 && Math.abs(dz) <= 2
                        ? com.heliosphere.core.Reg.getBlock("launch_pad").defaultBlockState() : net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
                for (int dy = 0; dy < 60; dy++) l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + dx, y + dy, z + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            }
            var console = new net.minecraft.core.BlockPos(x - 4, y, z);
            l.setBlockAndUpdate(console, com.heliosphere.core.Reg.getBlock("launch_console").defaultBlockState());
            var stack = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("rocket_qiming_1"));
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            var hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(x + 0.5, y, z + 0.5), net.minecraft.core.Direction.UP, new net.minecraft.core.BlockPos(x, y - 1, z), false);
            report.add("[info] place: " + stack.useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit)));
            var list = l.getEntitiesOfClass(com.heliosphere.rocketry.entity.RocketEntity.class, new net.minecraft.world.phys.AABB(x - 10, y - 4, z - 10, x + 10, y + 60, z + 10));
            if (list.isEmpty()) { report.add("[FAIL] no rocket"); return; }
            var r = list.get(0);
            report.add("[info] right-click (menu): " + r.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND) + " screen menu " + p.containerMenu.getClass().getSimpleName());
            p.closeContainer();
            var ch = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(console), net.minecraft.core.Direction.UP, console, false);
            report.add("[info] console: " + l.getBlockState(console).useWithoutItem(l, p, ch) + " menu " + p.containerMenu.getClass().getSimpleName()
                    + " rocket entity menu? " + (p.containerMenu instanceof com.heliosphere.rocketry.menu.RocketMenu));
            p.closeContainer();
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.teleportTo(r.getX() + 3, r.getY(), r.getZ());
            report.add("[info] boarded: " + com.heliosphere.rocketry.cabin.Boarding.board(r, p) + " vehicle " + p.getVehicle());
        });
        cmd(sp, "effect give @a resistance infinite 4 true");
        ctx.waitTicks(40);
        shot(ctx, "ride_board");
        cmd(sp, "execute as @a run hsrocket go");
        int last = 0;
        for (int t : new int[]{200, 360, 600, 900, 1300}) {
            ctx.waitTicks(t - last); last = t;
            server(sp, s -> { var p = player(s); report.add("[info] t" + 0 + ": vehicle " + p.getVehicle() + " y " + (int) p.getY()); });
            shot(ctx, "ride_" + t);
        }
    }

    // ---- strike aircraft: beyond-visual-range attacks, and air defence against them --------------------------

    private static double[] yawPitch(net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to) {
        var d = to.subtract(from);
        double yaw = Math.toDegrees(Math.atan2(-d.x, d.z));
        double pitch = -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        return new double[]{yaw, pitch};
    }

    private void bvr(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 6400 160 6400");
        ctx.waitTicks(60);
        cmd(sp, "gamemode creative @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            for (int dx = -20; dx <= 20; dx++) for (int dz = -20; dz <= 20; dz++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                for (int dy = 0; dy < 40; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            o[0] = x0; o[1] = g; o[2] = z0;
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
        });
        // 1. a close look: both aircraft loitering near a creative player (nothing to hunt), banking round
        java.util.UUID[] show = new java.util.UUID[2];
        server(sp, s -> {
            var l = s.overworld();
            var jet = com.heliosphere.planets.tech.TechCombat.spawn(l, "strike_jet", o[0] + 26, o[1] + 14, o[2] + 4, null);
            var drone = com.heliosphere.planets.tech.TechCombat.spawn(l, "strike_drone", o[0] - 18, o[1] + 10, o[2] + 14, null);
            show[0] = jet == null ? null : jet.getUUID(); show[1] = drone == null ? null : drone.getUUID();
            report.add("[info] bvr spawn: jet " + (jet != null) + " drone " + (drone != null));
        });
        ctx.runOnClient(mc -> { mc.options.hideGui = true; mc.gui.getChat().clearMessages(false); });
        for (int k = 0; k < 2; k++) for (int n = 0; n < 2; n++) {
            final int kk = k;
            ctx.waitTicks(n == 0 ? 30 : 45);
            double[] yp = new double[2];
            float[] info = new float[3];
            server(sp, s -> {
                var e = show[kk] == null ? null : s.overworld().getEntity(show[kk]);
                if (e == null) return;
                ServerPlayer p = player(s);
                var at = e.position().add(0, e.getBbHeight() / 2, 0);
                var dir = at.subtract(p.getEyePosition()).normalize();
                var side = new net.minecraft.world.phys.Vec3(-dir.z, 0, dir.x).normalize();                // stand off to the side and a little below, sun behind
                var cam = at.add(side.scale(9 + kk * -2)).add(e.getDeltaMovement().scale(6)).add(0, -3, 0);
                p.teleportTo(cam.x, cam.y - p.getEyeHeight(), cam.z);
                at = e.position().add(e.getDeltaMovement().scale(4)).add(0, e.getBbHeight() / 2, 0);
                p.getAbilities().flying = true; p.onUpdateAbilities();
                double[] r = yawPitch(p.getEyePosition(), at);
                yp[0] = r[0]; yp[1] = r[1];
                info[0] = (float) e.getDeltaMovement().horizontalDistance(); info[1] = (float) (e.getY() - o[1]);
            });
            look(ctx, (float) yp[0], (float) yp[1]);
            ctx.waitTicks(3);
            report.add(String.format("[info] bvr look %s: speed %.2f, height %.0f", k == 0 ? "jet" : "drone", info[0], info[1]));
            shot(ctx, "bvr_" + (k == 0 ? "jet" : "drone") + "_" + n);
        }
        ctx.runOnClient(mc -> mc.options.hideGui = false);
        server(sp, s -> { for (var id : show) { var e = id == null ? null : s.overworld().getEntity(id); if (e != null) e.discard(); } });

        // 2. the strike: a survival player out in the open, the jet 250 blocks east, the drone 230 west
        java.util.List<String> blasts = new java.util.concurrent.CopyOnWriteArrayList<>();
        com.heliosphere.planets.defense.sam.GuidedMissile.BLAST_HOOKS.add((level, missile, at) -> {
            if (missile.spec() != com.heliosphere.planets.defense.sam.MissileSpec.STANDOFF || level.players().isEmpty()) return;
            blasts.add(String.format("%.1f", at.distanceTo(level.players().get(0).position())));
        });
        java.util.UUID[] craft = new java.util.UUID[2];
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            p.teleportTo(o[0] + 0.5, o[1], o[2] + 0.5);
            p.getAbilities().invulnerable = true; p.onUpdateAbilities();
            com.heliosphere.hostiles.arsenal.StrikeCraft.launched = 0;
            var jet = com.heliosphere.planets.tech.TechCombat.spawn(l, "strike_jet", o[0] + 250, o[1] + 50, o[2], null);
            var drone = com.heliosphere.planets.tech.TechCombat.spawn(l, "strike_drone", o[0] - 230, o[1] + 60, o[2] + 40, null);
            craft[0] = jet == null ? null : jet.getUUID(); craft[1] = drone == null ? null : drone.getUUID();
        });
        java.util.List<String> launches = new java.util.ArrayList<>();
        double[] closest = {1e9, 1e9};
        boolean shotIncoming = false;
        int lastLaunched = 0;
        for (int i = 0; i < 160; i++) {
            ctx.waitTicks(10);
            int[] st = new int[2];
            double[] inc = new double[4];
            server(sp, s -> {
                var l = s.overworld();
                ServerPlayer p = player(s);
                for (int c = 0; c < 2; c++) {
                    var e = craft[c] == null ? null : l.getEntity(craft[c]);
                    if (e != null) closest[c] = Math.min(closest[c], e.distanceTo(p));
                }
                st[0] = com.heliosphere.hostiles.arsenal.StrikeCraft.launched;
                double best = 1e9;
                for (var m : l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, p.getBoundingBox().inflate(120))) {
                    if (m.spec() != com.heliosphere.planets.defense.sam.MissileSpec.STANDOFF) continue;
                    double d = m.distanceTo(p);
                    if (d < best && d > 25) { best = d; double[] r = yawPitch(p.getEyePosition(), m.position()); inc[0] = r[0]; inc[1] = r[1]; inc[2] = d; inc[3] = 1; }
                }
            });
            if (st[0] > lastLaunched) {
                lastLaunched = st[0];
                launches.add(String.format("%.0f", com.heliosphere.hostiles.arsenal.StrikeCraft.lastLaunchRange));
            }
            if (!shotIncoming && inc[3] > 0 && inc[2] < 90) {
                look(ctx, (float) inc[0], (float) inc[1]);
                shot(ctx, "bvr_incoming");
                shotIncoming = true;
            }
            if (st[0] >= 5 && blasts.size() >= 3) break;
        }
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            StringBuilder b = new StringBuilder();
            for (int c = 0; c < 2; c++) {
                var e = craft[c] == null ? null : l.getEntity(craft[c]);
                b.append(c == 0 ? "jet " : "drone ").append(e == null ? "gone" : String.format("at %.0f blocks, %.0f up", e.distanceTo(p), e.getY() - o[1])).append(String.format(" (closest %.0f); ", closest[c]));
            }
            report.add("[info] bvr strike: launches " + com.heliosphere.hostiles.arsenal.StrikeCraft.launched + " from ranges " + launches + "; blasts at " + blasts + " blocks from the player; " + b);
        });

        // 3. under a roof: no launches
        server(sp, s -> {
            var l = s.overworld();
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, new net.minecraft.world.phys.AABB(o[0] - 400, o[1] - 60, o[2] - 400, o[0] + 400, o[1] + 300, o[2] + 400)))
                m.discard();                                                                          // missiles still in the air would blow the hut open
            int hx = o[0] + 30, hy = o[1] + 12, hz = o[2] + 30;                                   // a closed hut with a floor, clear of the craters
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = -1; dy <= 3; dy++)
                l.setBlock(new net.minecraft.core.BlockPos(hx + dx, hy + dy, hz + dz), Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == 3 || dy == -1
                        ? net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            ServerPlayer p = player(s);
            p.teleportTo(hx + 0.5, hy, hz + 0.5);
            report.add("[info] hut: open above the eye " + (p.getEyeY() >= l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ())));
            com.heliosphere.hostiles.arsenal.StrikeCraft.launched = 0;
        });
        ctx.waitTicks(500);
        server(sp, s -> report.add("[info] bvr inside a closed hut: launches in 25 s " + com.heliosphere.hostiles.arsenal.StrikeCraft.launched + " last check: " + com.heliosphere.hostiles.arsenal.StrikeCraft.lastReason
                + " player at " + player(s).blockPosition().toShortString()));
        server(sp, s -> {
            var l = s.overworld();
            player(s).teleportTo(o[0] + 0.5, o[1] + 1, o[2] + 0.5);
        });

        // 4. air defence: a BUK battery beside the player; new aircraft come in, missiles are intercepted, aircraft shot down
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            for (var id : craft) { var e = id == null ? null : l.getEntity(id); if (e != null) e.discard(); }
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, new net.minecraft.core.BlockPos(o[0] - 8, o[1], o[2] - 6), p, null);
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, new net.minecraft.core.BlockPos(o[0] + 8, o[1], o[2] - 6), p, null);
            var bat = new net.minecraft.core.BlockPos(o[0], o[1], o[2] - 12);
            l.setBlock(bat, com.heliosphere.planets.defense.sam.SamSites.BATTERY.defaultBlockState(), 3);
            com.heliosphere.planets.defense.sam.SamSites.BATTERY.setPlacedBy(l, bat, l.getBlockState(bat), p, new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.sam.SamSites.BATTERY));
            com.heliosphere.planets.defense.sam.GuidedMissile.shotDownCount = 0;
            com.heliosphere.hostiles.arsenal.StrikeCraft.launched = 0;
            var jet = com.heliosphere.planets.tech.TechCombat.spawn(l, "strike_jet", o[0] + 30, o[1] + 50, o[2] - 300, null);
            var drone = com.heliosphere.planets.tech.TechCombat.spawn(l, "strike_drone", o[0] - 40, o[1] + 60, o[2] - 280, null);
            craft[0] = jet == null ? null : jet.getUUID(); craft[1] = drone == null ? null : drone.getUUID();
        });
        java.util.Set<java.util.UUID> sams = new java.util.HashSet<>();
        boolean[] kills = new boolean[2];
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((dead, src) -> {
            for (int c = 0; c < 2; c++) if (dead.getUUID().equals(craft[c])) kills[c] = true;
        });
        int tick = 0;
        boolean shotEngage = false;
        for (; tick < 2400; tick += 10) {
            ctx.waitTicks(10);
            boolean[] dead = new boolean[2];
            server(sp, s -> {
                var l = s.overworld();
                for (int c = 0; c < 2; c++) { var e = craft[c] == null ? null : l.getEntity(craft[c]); dead[c] = e != null && !e.isAlive() || e == null && kills[c]; if (e != null && !e.isAlive()) kills[c] = true; }
                for (var m : l.getEntitiesOfClass(com.heliosphere.planets.defense.sam.GuidedMissile.class, new net.minecraft.world.phys.AABB(o[0] - 500, o[1] - 50, o[2] - 500, o[0] + 500, o[1] + 300, o[2] + 500)))
                    if (m.side() == com.heliosphere.planets.defense.sam.GuidedMissile.Side.DEFENCE) sams.add(m.getUUID());
            });
            if (!shotEngage && !sams.isEmpty()) { look(ctx, 180, -20); ctx.waitTicks(6); shot(ctx, "bvr_sam_engage"); shotEngage = true; }
            if (dead[0] && dead[1]) break;
        }
        int t = tick;
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            StringBuilder b = new StringBuilder();
            for (int c = 0; c < 2; c++) {
                var e = craft[c] == null ? null : l.getEntity(craft[c]);
                b.append(c == 0 ? "jet " : "drone ").append(kills[c] ? "shot down" : e == null ? "not loaded" : String.format("alive %.0f hp at %.0f blocks", ((net.minecraft.world.entity.LivingEntity) e).getHealth(), e.distanceTo(p))).append("; ");
            }
            report.add("[info] bvr vs air defence after " + t + " ticks: SAMs fired " + sams.size() + ", enemy missiles launched " + com.heliosphere.hostiles.arsenal.StrikeCraft.launched
                    + ", intercepted " + com.heliosphere.planets.defense.sam.GuidedMissile.shotDownCount + "; " + b);
            p.getAbilities().invulnerable = false; p.onUpdateAbilities();
        });
        shot(ctx, "bvr_after");
        cmd(sp, "gamemode creative @a");
    }

    // ---- the crew of an air-defence vehicle: engine sound, no player on the roof, the wrench carries the vehicle --

    private void crew(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 5600 140 5600");
        ctx.waitTicks(60);
        cmd(sp, "gamemode creative @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            for (int dx = -20; dx <= 20; dx++) for (int dz = -40; dz <= 20; dz++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                for (int dy = 0; dy < 12; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            o[0] = x0; o[1] = g; o[2] = z0;
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, new net.minecraft.core.BlockPos(x0, g, z0), p, 4);
            sam(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, new net.minecraft.core.BlockPos(x0 + 10, g, z0), p, null);
            p.teleportTo(x0 + 3.5, g, z0 + 6.5);
        });
        ctx.waitTicks(10);
        server(sp, s -> com.heliosphere.planets.defense.sam.SamOperation.board(player(s), samNear(s.overworld(), com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, o[0], o[1], o[2])));
        for (int i = 0; i < 20; i++) { ctx.runOnClient(mc -> com.heliosphere.planets.defense.sam.client.SamEngineSound.stepForTest()); ctx.waitTicks(1); }
        float[] idle = new float[3];
        ctx.runOnClient(mc -> report.add("[info] engine sound file: " + mc.getResourceManager().getResource(net.minecraft.resources.Identifier.fromNamespaceAndPath("heliosphere", "sounds/sam_engine.ogg")).isPresent()
                + ", start: " + mc.getResourceManager().getResource(net.minecraft.resources.Identifier.fromNamespaceAndPath("heliosphere", "sounds/sam_engine_start.ogg")).isPresent()
                + ", event registered: " + (mc.getSoundManager().getSoundEvent(net.minecraft.resources.Identifier.fromNamespaceAndPath("heliosphere", "sam_engine")) != null)));
        ctx.runOnClient(mc -> { var r = com.heliosphere.planets.defense.sam.client.SamEngineSound.state(); idle[0] = r[0]; idle[1] = r[1]; idle[2] = r[2]; });
        report.add(String.format("[info] crew idle: engines running %.0f, volume %.2f, pitch %.2f", idle[0], idle[1], idle[2]));
        ctx.runOnClient(mc -> { mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); mc.options.keyUp.setDown(true); });
        for (int i = 0; i < 50; i++) { ctx.runOnClient(mc -> com.heliosphere.planets.defense.sam.client.SamEngineSound.stepForTest()); ctx.waitTicks(1); }
        float[] run = new float[3];
        ctx.runOnClient(mc -> { var r = com.heliosphere.planets.defense.sam.client.SamEngineSound.state(); run[0] = r[0]; run[1] = r[1]; run[2] = r[2]; });
        report.add(String.format("[info] crew driving: engines running %.0f, volume %.2f, pitch %.2f", run[0], run[1], run[2]));
        look(ctx, 150, 15);
        ctx.waitTicks(4);
        shot(ctx, "crew_drive_3p");
        ctx.runOnClient(mc -> mc.options.keyUp.setDown(false));
        ctx.waitTicks(30);
        // a second player's view: stand beside it and look at the crewed vehicle (the crew is not drawn)
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        int[] vis = new int[2];
        ctx.runOnClient(mc -> {
            var p = mc.player;
            var v = p.getVehicle();
            var all = new net.minecraft.client.renderer.culling.Frustum(new org.joml.Matrix4f(), new org.joml.Matrix4f()) {
                @Override public boolean isVisible(net.minecraft.world.phys.AABB box) { return true; }
            };
            vis[0] = v == null ? -1 : (mc.getEntityRenderDispatcher().shouldRender(p, all, p.getX() + 6, p.getY(), p.getZ()) ? 1 : 0);
            vis[1] = v != null && mc.getEntityRenderDispatcher().shouldRender(v, all, p.getX() + 6, p.getY(), p.getZ()) ? 1 : 0;
        });
        report.add("[info] crew drawn while aboard: " + (vis[0] == 1 ? "yes (bad)" : vis[0] == 0 ? "no" : "not aboard") + ", vehicle drawn " + (vis[1] == 1));
        server(sp, s -> player(s).stopRiding());
        for (int i = 0; i < 60; i++) { ctx.runOnClient(mc -> com.heliosphere.planets.defense.sam.client.SamEngineSound.stepForTest()); ctx.waitTicks(1); }
        float[] off = new float[3];
        ctx.runOnClient(mc -> { var r = com.heliosphere.planets.defense.sam.client.SamEngineSound.state(); off[0] = r[0]; off[1] = r[1]; off[2] = r[2]; });
        report.add(String.format("[info] crew out: engines running %.0f", off[0]));

        // the wrench: the launcher goes into it, the radar (wrench full) into its item, the launcher rolls out again
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            var wrench = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("sam_wrench"));
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, wrench);
            var tel = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, o[0], o[1], o[2]);
            int ammo = tel.ammo();
            tel.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            var held = p.getMainHandItem();
            report.add("[info] wrench stow: launcher removed " + tel.isRemoved() + ", wrench carries " + com.heliosphere.planets.defense.sam.SamWrenchItem.stored(held)
                    + " (ammo was " + ammo + "), glint " + held.hasFoil());
            var radar = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TADS, o[0], o[1], o[2]);
            radar.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            int n = 0; for (var st : p.getInventory().getNonEquipmentItems()) if (st.getItem() == com.heliosphere.planets.defense.sam.SamSites.VEHICLE_ITEMS.get(com.heliosphere.planets.defense.sam.SamKind.BUK_TADS)) n += st.getCount();
            report.add("[info] wrench full: radar removed " + radar.isRemoved() + ", radar items " + n);
            var at = new net.minecraft.core.BlockPos(o[0] - 6, o[1] - 1, o[2] - 12);
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at).add(0, 0.5, 0), net.minecraft.core.Direction.UP, at, false);
            var r = held.useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
            var back = samNear(l, com.heliosphere.planets.defense.sam.SamKind.BUK_TELAR, o[0], o[1], o[2]);
            report.add("[info] wrench deploy: " + r + ", launcher " + (back == null ? "missing" : "back with ammo " + back.ammo()) + ", wrench now carries " + com.heliosphere.planets.defense.sam.SamWrenchItem.stored(p.getMainHandItem()));
            p.teleportTo(o[0] - 6.5, o[1], o[2] - 1.5);
        });
        look(ctx, 180, 10);
        ctx.waitTicks(10);
        shot(ctx, "crew_wrench_deployed");
        cmd(sp, "gamemode creative @a");
    }

    // ---- the missile camera: hold U to ride behind the last missile you fired, drag to look round it ------------

    private void missileCam(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        int[] ids = {-1, -1};
        int[] tgt = {-1};
        cmd(sp, "execute in minecraft:overworld run tp @p 7200 160 7200");
        ctx.waitTicks(60);
        cmd(sp, "gamemode creative @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = Math.max(l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0), 200) + 20;   // open sky
            o[0] = x0; o[1] = g; o[2] = z0;
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
            var m = com.heliosphere.planets.tech.TechCombat.spawn(l, "assault_drone", x0 + 20, g + 25, z0 - 150, null);
            if (m != null) { m.setNoAi(true); m.setPersistenceRequired(); tgt[0] = m.getId(); }
            report.add("[info] missile cam target spawned " + (m != null));
        });
        look(ctx, 180, -12);
        ctx.waitTicks(20);
        // two missiles, half a second apart: the camera follows the second
        for (int i = 0; i < 2; i++) {
            final int n = i;
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = s.overworld();
                var target = l.getEntity(tgt[0]);
                var from = p.getEyePosition().add(0, -0.2, 0);
                var m = com.heliosphere.planets.defense.sam.GuidedMissile.launch(l, com.heliosphere.planets.defense.sam.MissileSpec.PLAYER, p,
                        com.heliosphere.planets.defense.sam.GuidedMissile.Side.DEFENCE, target, from, p.getLookAngle().add(n * 0.15, 0.08, 0), 40, 0);
                ids[n] = m.getId();
            });
            ctx.waitTicks(10);
        }
        ctx.runOnClient(mc -> com.heliosphere.planets.defense.sam.client.MissileCamera.key().setDown(true));
        ctx.waitTicks(12);
        float[] yaw0 = new float[1];
        ctx.runOnClient(mc -> {
            var cam = mc.gameRenderer.getMainCamera();
            var m = mc.level.getEntity(ids[1]);
            yaw0[0] = mc.player.getYRot();
            report.add(String.format("[info] missile cam: active %s, follows the second missile %s (first %d, second %d), camera %.1f blocks from it, player %.0f blocks away",
                    com.heliosphere.planets.defense.sam.client.MissileCamera.active(), com.heliosphere.planets.defense.sam.client.MissileCamera.tracked() == ids[1], ids[0], ids[1],
                    m == null ? -1 : cam.position().distanceTo(m.position()), m == null ? -1 : mc.player.distanceTo(m)));
        });
        shot(ctx, "missilecam_follow");
        // drag the mouse: the view swings round the missile; the player does not turn
        ctx.runOnClient(mc -> mc.player.turn(600, -150));
        ctx.waitTicks(3);
        ctx.runOnClient(mc -> {
            var st = com.heliosphere.planets.defense.sam.client.MissileCamera.state();
            report.add(String.format("[info] missile cam drag: view %.0f deg round, %.0f deg up; player turned %.1f deg", st[1], -st[2], mc.player.getYRot() - yaw0[0]));
        });
        shot(ctx, "missilecam_drag");
        ctx.runOnClient(mc -> { com.heliosphere.planets.defense.sam.client.MissileCamera.zoom(-6); mc.player.turn(-600, 150); });
        ctx.waitTicks(3);
        ctx.runOnClient(mc -> report.add(String.format("[info] missile cam zoom: distance %.1f", com.heliosphere.planets.defense.sam.client.MissileCamera.state()[0])));
        shot(ctx, "missilecam_zoom");
        // until it goes off: the view stays over the spot, then comes home although U is still held
        boolean gone = false;
        for (int i = 0; i < 60 && !gone; i++) {
            ctx.waitTicks(5);
            boolean[] g = new boolean[1];
            ctx.runOnClient(mc -> { var m = mc.level.getEntity(ids[1]); g[0] = m == null || m.isRemoved(); });
            gone = g[0];
        }
        ctx.waitTicks(6);
        ctx.runOnClient(mc -> report.add("[info] missile cam after impact: still watching " + com.heliosphere.planets.defense.sam.client.MissileCamera.active()));
        shot(ctx, "missilecam_impact");
        ctx.waitTicks(40);
        ctx.runOnClient(mc -> {
            var cam = mc.gameRenderer.getMainCamera();
            report.add(String.format("[info] missile cam later: active %s, camera %.1f blocks from the player", com.heliosphere.planets.defense.sam.client.MissileCamera.active(), cam.position().distanceTo(mc.player.getEyePosition())));
        });
        ctx.runOnClient(mc -> com.heliosphere.planets.defense.sam.client.MissileCamera.key().setDown(false));
        server(sp, s -> {
            var l = s.overworld();
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, new net.minecraft.world.phys.AABB(o[0] - 60, o[1], o[2] - 220, o[0] + 60, o[1] + 120, o[2] - 80)))
                report.add("[info] missile cam target: " + m.getType().toShortString() + " alive " + m.isAlive());
        });
    }

    /** Places every pre-assembled rocket and writes the parts each one is made of (run-fx/prefab-parts.json). */
    private void prefabs(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        String only = System.getProperty("heliosphere.test.prefab", "");
        String[] all = {"rocket_sounding", "rocket_qiming_1", "rocket_qiming_2", "rocket_dawn_3", "rocket_prospector", "rocket_europa_surveyor",
                "rocket_titan_explorer", "rocket_horizon_x", "rocket_phobos_clipper", "rocket_enceladus_pioneer"};
        String[] ids = only.isEmpty() ? all : only.split("\\+");
        cmd(sp, "execute in minecraft:overworld run tp @p 8000 200 8000");
        ctx.waitTicks(60);
        StringBuilder json = new StringBuilder("{");
        for (int n = 0; n < ids.length; n++) {
            final String id = ids[n];
            final int k = n;
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = p.level();
                int x = 8000 + (k % 5) * 32, z = 8000 + (k / 5) * 32, y = 200;
                for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
                    for (int dy = 0; dy < 60; dy++) l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + dx, y + dy, z + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                    l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + dx, y - 1, z + dz), Math.abs(dx) <= 4 && Math.abs(dz) <= 4
                            ? com.heliosphere.core.Reg.getBlock("launch_pad").defaultBlockState() : net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
                }
                var stack = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get(id));
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
                var hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(x + 0.5, y, z + 0.5), net.minecraft.core.Direction.UP, new net.minecraft.core.BlockPos(x, y - 1, z), false);
                report.add("[info] place " + id + ": " + stack.useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit)));
            });
            ctx.waitTicks(20);
            server(sp, s -> {
                ServerPlayer p = player(s);
                var l = p.level();
                int x = 8000 + (k % 5) * 32, z = 8000 + (k / 5) * 32, y = 200;
                var list = l.getEntitiesOfClass(com.heliosphere.rocketry.entity.RocketEntity.class, new net.minecraft.world.phys.AABB(x - 6, y - 4, z - 6, x + 6, y + 80, z + 6));
                if (list.isEmpty()) { report.add("[FAIL] prefab " + id + " not placed: " + p.getMainHandItem()); return; }
                var r = list.get(0);
                java.util.Map<String, Integer> c = new java.util.TreeMap<>();
                for (var part : r.structure().parts()) c.merge(part.spec(), 1, Integer::sum);
                report.add("[info] prefab " + id + ": " + c);
                if (json.length() > 1) json.append(',');
                json.append('"').append(id).append("\":{");
                boolean first = true;
                for (var e : c.entrySet()) { if (!first) json.append(','); first = false; json.append('"').append(e.getKey()).append("\":").append(e.getValue()); }
                json.append('}');
                for (var e : list) e.discard();
            });
            ctx.waitTicks(5);
        }
        json.append('}');
        try { Files.writeString(Path.of("prefab-parts.json"), json.toString()); } catch (IOException e) { report.add("[FAIL] " + e); }
    }

    /** A player sealed in a room 14 blocks underground: diggers, the drill walker, a bunker buster, a siege's cave infiltrators, sabotage. */
    private void underground(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 9000 120 9000");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            int y0 = g - 14;
            for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) for (int dy = -1; dy <= 4; dy++) {
                boolean shell = Math.abs(dx) == 4 || Math.abs(dz) == 4 || dy == -1 || dy == 4;
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + dx, y0 + dy, z0 + dz), shell ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
                        : Math.abs(dx) <= 2 && Math.abs(dz) <= 2 && dy <= 2 ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            }
            o[0] = x0; o[1] = g; o[2] = z0;
            p.teleportTo(x0 + 0.5, y0, z0 + 0.5);
            p.getAbilities().invulnerable = true; p.onUpdateAbilities();
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            com.heliosphere.hostiles.arsenal.Underground.blocksDug = 0;
            report.add("[info] underground: surface y " + g + ", room y " + y0 + ", covered " + com.heliosphere.hostiles.arsenal.Underground.covered(l, p) + ", deep " + com.heliosphere.hostiles.arsenal.Underground.deep(l, p));
        });
        // 1. an ordinary walker on the surface, 12 blocks off
        java.util.UUID[] id = new java.util.UUID[1];
        for (String kind : new String[]{"security_walker", "drill_walker"}) {
            server(sp, s -> {
                var l = s.overworld();
                ServerPlayer p = player(s);
                int x = o[0] + (kind.startsWith("s") ? 12 : -12);
                int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, o[2]);
                var m = com.heliosphere.planets.tech.TechCombat.spawn(l, kind, x + 0.5, y, o[2] + 0.5, p);
                m.setPersistenceRequired(); m.setTarget(p);
                id[0] = m.getUUID();
                com.heliosphere.hostiles.arsenal.Underground.blocksDug = 0;
            });
            StringBuilder trace = new StringBuilder();
            int limit = kind.startsWith("s") ? 1600 : 800;
            for (int t = 0; t < limit; t += 100) {
                ctx.waitTicks(100);
                server(sp, s -> {
                    var e = s.overworld().getEntity(id[0]);
                    if (e != null) { var m = (com.heliosphere.planets.tech.TechMob) e; m.setTarget(player(s)); trace.append(String.format("%.0f/%d ", e.distanceTo(player(s)), e.getBlockY())); }
                });
            }
            server(sp, s -> {
                var e = s.overworld().getEntity(id[0]);
                report.add("[info] underground " + kind + ": distance/y every 5 s " + trace + "; blocks dug " + com.heliosphere.hostiles.arsenal.Underground.blocksDug);
                if (e != null) {
                    ServerPlayer p = player(s);
                    var at = e.position().add(0, 1, 0);
                    var dir = at.subtract(p.getEyePosition());
                    p.setYRot((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
                    p.setXRot((float) -Math.toDegrees(Math.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z))));
                }
            });
            ctx.waitTicks(5);
            double[] yp = new double[2];
            server(sp, s -> { yp[0] = player(s).getYRot(); yp[1] = player(s).getXRot(); });
            look(ctx, (float) yp[0], (float) yp[1]);
            shot(ctx, "underground_" + kind);
            server(sp, s -> { var e = s.overworld().getEntity(id[0]); if (e != null) e.discard(); });
        }
        // 2. a bunker buster from 60 blocks up
        java.util.List<String> blasts = new java.util.concurrent.CopyOnWriteArrayList<>();
        com.heliosphere.planets.defense.sam.GuidedMissile.BLAST_HOOKS.add((level, missile, at) -> {
            if (missile.spec() != com.heliosphere.planets.defense.sam.MissileSpec.PENETRATOR || level.players().isEmpty()) return;
            blasts.add(String.format("y %.0f (bored %d, %.1f from player)", at.y, missile.bored, at.distanceTo(level.players().get(0).position())));
        });
        server(sp, s -> {
            ServerPlayer p = player(s);
            var from = new net.minecraft.world.phys.Vec3(o[0] + 25, o[1] + 60, o[2]);
            com.heliosphere.hostiles.arsenal.Underground.penetrator(s.overworld(), null, p, from, p.position().subtract(from).normalize(), 20, 8);
        });
        for (int i = 0; i < 40 && blasts.isEmpty(); i++) ctx.waitTicks(10);
        report.add("[info] underground bunker buster: " + blasts);
        // 3. a siege on the buried home: cave infiltrators, drills, bunker busters
        cmd(sp, "execute as @p run hssiege infiltration 6");
        ctx.waitTicks(420);
        server(sp, s -> {
            var l = s.overworld();
            int under = 0, top = 0;
            StringBuilder kinds = new StringBuilder();
            for (var m : l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, new net.minecraft.world.phys.AABB(o[0] - 80, o[1] - 40, o[2] - 80, o[0] + 80, o[1] + 60, o[2] + 80))) {
                if (!m.getTags().contains("heliosphere.siege")) continue;
                int h = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, m.getBlockX(), m.getBlockZ());
                if (m.getY() < h - 4) under++; else top++;
                kinds.append(m.role().id()).append(m.getY() < h - 4 ? "(cave) " : " ");
            }
            report.add("[info] underground siege: " + under + " came out of caves, " + top + " on the surface: " + kinds + " (no place found: " + com.heliosphere.hostiles.siege.Sieges.spawnFails + ")");
            report.add("[info] timeline: asteroid in " + String.format("%.1f", com.heliosphere.core.story.Story.asteroidDays(s)) + " days, evolution stage " + com.heliosphere.hostiles.arsenal.Evolution.stage()
                    + ", siege gap at stages 1/8/15: " + com.heliosphere.hostiles.arsenal.Evolution.siegeGap(1, false) / 24000f + "/" + com.heliosphere.hostiles.arsenal.Evolution.siegeGap(8, false) / 24000f + "/" + com.heliosphere.hostiles.arsenal.Evolution.siegeGap(15, false) / 24000f + " days");
        });
        ctx.waitTicks(200);
        report.add("[info] underground siege bunker busters so far: " + blasts.size());
        // 4. sabotage: battery packs on the surface by the home; a siege that cannot reach the player turns on them
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            com.heliosphere.hostiles.arsenal.Underground.sabotaged = 0;
            for (int i = 0; i < 3; i++) {
                int x = o[0] + 6 + i * 3, z = o[2] + 4;
                int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                var at = new net.minecraft.core.BlockPos(x, y, z);
                l.setBlock(at, com.heliosphere.planets.defense.sam.SamSites.BATTERY.defaultBlockState(), 3);
                com.heliosphere.planets.defense.sam.SamSites.BATTERY.setPlacedBy(l, at, l.getBlockState(at), p, new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.sam.SamSites.BATTERY));
            }
        });
        cmd(sp, "execute as @p run hssiege assault 3");
        for (int i = 0; i < 90; i++) {
            ctx.waitTicks(20);
            int[] n = new int[1];
            server(sp, s -> n[0] = com.heliosphere.hostiles.arsenal.Underground.sabotaged);
            if (n[0] >= 1) break;
        }
        server(sp, s -> {
            report.add("[info] underground sabotage: surface machines wrecked " + com.heliosphere.hostiles.arsenal.Underground.sabotaged + ", blocks dug in total " + com.heliosphere.hostiles.arsenal.Underground.blocksDug);
            ServerPlayer p = player(s);
            p.getAbilities().invulnerable = false; p.onUpdateAbilities();
        });
        cmd(sp, "gamemode creative @a");
    }

    /** The shoulder sentry: clipped onto an iron chestplate in the inventory, worn, shoots husks, charges by a battery cabinet, taken off with its charge. */
    private void portable(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in minecraft:overworld run tp @p 9600 120 9600");
        ctx.waitTicks(60);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = s.overworld();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            for (int dx = -14; dx <= 14; dx++) for (int dz = -8; dz <= 22; dz++) {
                l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                for (int dy = 0; dy < 8; dy++) l.setBlock(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            o[0] = x0; o[1] = g; o[2] = z0;
            var cab = new net.minecraft.core.BlockPos(x0 + 1, g, z0);
            l.setBlockAndUpdate(cab, com.heliosphere.core.Reg.getBlock("lithium_battery_cabinet").defaultBlockState());
            if (l.getBlockEntity(cab) instanceof com.heliosphere.core.machine.EnergyNode n) n.setEnergy(200000);
            // in the inventory: the chestplate in slot 9, the sentry on the cursor clicked onto it
            p.getInventory().setItem(9, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE));
            var sentry = new net.minecraft.world.item.ItemStack(com.heliosphere.planets.defense.mk.Sentries.PORTABLE_ITEM);
            com.heliosphere.planets.defense.mk.PortableSentryItem.setEnergy(sentry, 1000);
            net.minecraft.world.inventory.Slot slot = null;
            for (var sl : p.inventoryMenu.slots) if (sl.container == p.getInventory() && sl.getContainerSlot() == 9) slot = sl;
            // a Mk III kit onto the sentry first
            p.getInventory().setItem(10, sentry);
            net.minecraft.world.inventory.Slot sslot = null;
            for (var sl : p.inventoryMenu.slots) if (sl.container == p.getInventory() && sl.getContainerSlot() == 10) sslot = sl;
            var kit3 = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("turret_kit_mk3"));
            boolean up = sentry.overrideOtherStackedOnMe(kit3, sslot, net.minecraft.world.inventory.ClickAction.PRIMARY, p, null);
            report.add("[info] shoulder kit on sentry: " + up + ", sentry Mk " + com.heliosphere.planets.defense.mk.PortableSentryItem.mk(sentry) + ", kit used " + kit3.isEmpty() + ", charge " + com.heliosphere.planets.defense.mk.PortableSentryItem.energy(sentry));
            p.getInventory().setItem(10, net.minecraft.world.item.ItemStack.EMPTY);
            boolean done = sentry.overrideStackedOnOther(slot, net.minecraft.world.inventory.ClickAction.PRIMARY, p);
            var chest = p.getInventory().getItem(9);
            report.add("[info] shoulder fit: " + done + ", sentry left " + sentry.getCount() + ", chestplate carries " + com.heliosphere.planets.gear.ShoulderSentry.charge(chest) + " FE, Mk " + com.heliosphere.planets.gear.ShoulderSentry.mk(chest));
            var kit5 = new net.minecraft.world.item.ItemStack(com.heliosphere.core.Reg.get("turret_kit_mk5"));
            boolean up5 = chest.overrideOtherStackedOnMe(kit5, slot, net.minecraft.world.inventory.ClickAction.PRIMARY, p, null);
            report.add("[info] shoulder kit on armour: " + up5 + ", Mk " + com.heliosphere.planets.gear.ShoulderSentry.mk(chest) + ", capacity " + com.heliosphere.planets.gear.ShoulderSentry.capacity(com.heliosphere.planets.gear.ShoulderSentry.mk(chest)) + ", charge " + com.heliosphere.planets.gear.ShoulderSentry.charge(chest));
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, chest.copy());
            p.getInventory().setItem(9, net.minecraft.world.item.ItemStack.EMPTY);
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            p.setYRot(0); p.setYBodyRot(0); p.setYHeadRot(0);
            for (int i = 0; i < 3; i++) {
                var h = net.minecraft.world.entity.EntityType.HUSK.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                h.setPos(x0 - 4 + i * 4 + 0.5, g, z0 + 12.5); h.setNoAi(true); h.setPersistenceRequired(); l.addFreshEntity(h);
            }
            for (int i = 0; i < 2; i++) {
                var w = com.heliosphere.planets.tech.TechCombat.spawn(l, "siege_walker", x0 - 5 + i * 10 + 0.5, g, z0 + 18.5, null);
                if (w != null) { w.setNoAi(true); w.setPersistenceRequired(); }
            }
            com.heliosphere.planets.gear.ShoulderSentry.shots = 0;
        });
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
        look(ctx, 0, 15);
        ctx.waitTicks(12);
        shot(ctx, "shoulder_front");
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
        look(ctx, 30, 10);
        ctx.waitTicks(6);
        shot(ctx, "shoulder_back");
        ctx.waitTicks(200);
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            int husks = l.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Husk.class, new net.minecraft.world.phys.AABB(o[0] - 20, o[1] - 4, o[2] - 4, o[0] + 20, o[1] + 8, o[2] + 30)).size();
            var chest = p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            int walkers = l.getEntitiesOfClass(com.heliosphere.planets.tech.TechMob.class, new net.minecraft.world.phys.AABB(o[0] - 20, o[1] - 4, o[2] - 4, o[0] + 20, o[1] + 8, o[2] + 30)).size();
            report.add("[info] shoulder Mk 5: shots " + com.heliosphere.planets.gear.ShoulderSentry.shots + " in 10 s, husks left " + husks + "/3, siege walkers (280 hp, armour 16) left " + walkers + "/2, charge after 10 s next to a battery cabinet " + com.heliosphere.planets.gear.ShoulderSentry.charge(chest));
            // take it off: the chestplate back in the inventory, right-clicked with an empty cursor
            p.getInventory().setItem(9, chest.copy());
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
            var inv = p.getInventory().getItem(9);
            net.minecraft.world.inventory.Slot slot = null;
            for (var sl : p.inventoryMenu.slots) if (sl.container == p.getInventory() && sl.getContainerSlot() == 9) slot = sl;
            net.minecraft.world.item.ItemStack[] cursor = {net.minecraft.world.item.ItemStack.EMPTY};
            var access = new net.minecraft.world.entity.SlotAccess() {
                @Override public net.minecraft.world.item.ItemStack get() { return cursor[0]; }
                @Override public boolean set(net.minecraft.world.item.ItemStack st) { cursor[0] = st; return true; }
            };
            boolean off = inv.overrideOtherStackedOnMe(net.minecraft.world.item.ItemStack.EMPTY, slot, net.minecraft.world.inventory.ClickAction.SECONDARY, p, access);
            report.add("[info] shoulder take off: " + off + ", cursor " + cursor[0] + " with " + com.heliosphere.planets.defense.mk.PortableSentryItem.energy(cursor[0]) + " FE, Mk " + com.heliosphere.planets.defense.mk.PortableSentryItem.mk(cursor[0]) + ", chestplate still carries " + com.heliosphere.planets.gear.ShoulderSentry.charge(inv));
        });
        ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        cmd(sp, "gamemode creative @a");
    }

    /** Ores in freshly generated chunks (counted per 3x3 chunks), and a wall of every ore on stone and deepslate. */
    private void ores(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        String[] ores = {"graphite", "bauxite", "ilmenite", "cassiterite", "galena", "sphalerite", "pentlandite", "chromite", "halite", "sulfur", "fluorite",
                "spodumene", "apatite", "titanomagnetite", "molybdenite", "cobaltite", "monazite", "wolframite", "pyrochlore", "beryl", "uraninite", "sperrylite"};
        cmd(sp, "execute in minecraft:overworld run tp @p 24000 150 24000");
        ctx.waitTicks(100);
        sp.getClientWorld().waitForChunksRender();
        server(sp, s -> {
            var l = s.overworld();
            ServerPlayer p = player(s);
            java.util.Map<String, Integer> n = new java.util.TreeMap<>();
            int cx = p.getBlockX() >> 4, cz = p.getBlockZ() >> 4;
            var m = new net.minecraft.core.BlockPos.MutableBlockPos();
            for (int ax = cx - 1; ax <= cx + 1; ax++) for (int az = cz - 1; az <= cz + 1; az++) {
                var c = l.getChunk(ax, az);
                for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = -64; y < 140; y++) {
                    var st = c.getBlockState(m.set((ax << 4) + x, y, (az << 4) + z));
                    String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
                    if (id.endsWith("_ore")) n.merge(id.replace("deepslate_", ""), 1, Integer::sum);
                }
            }
            report.add("[info] ores in 3x3 fresh chunks: " + n);
            // the wall: two rows, stone ores above deepslate ones
            int x0 = p.getBlockX() - 11, y0 = 200, z0 = p.getBlockZ() + 6;
            for (int i = 0; i < ores.length; i++) {
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + i, y0 + 1, z0), com.heliosphere.core.Reg.getBlock(ores[i] + "_ore").defaultBlockState());
                var deep = com.heliosphere.core.Reg.getBlock("deepslate_" + ores[i] + "_ore");
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + i, y0, z0), deep == null ? net.minecraft.world.level.block.Blocks.DEEPSLATE.defaultBlockState() : deep.defaultBlockState());
            }
            p.teleportTo(p.getBlockX() + 0.5, y0, p.getBlockZ() - 6.5);
            p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        cmd(sp, "gamemode creative @a");
        ctx.runOnClient(mc -> mc.options.hideGui = true);
        look(ctx, 0, 0);
        ctx.waitTicks(30);
        shot(ctx, "ores_wall");
        ctx.runOnClient(mc -> mc.options.hideGui = false);
    }

    /** The habitat field on the Moon: a box of force-field panels round an emitter; air, temperature and gravity inside and out; a hole. */
    private void habitat(ClientGameTestContext ctx, TestSingleplayerContext sp) {
        int[] o = new int[3];
        cmd(sp, "execute in heliosphere:moon run tp @p 0 140 0");
        ctx.waitTicks(80);
        cmd(sp, "gamemode survival @a");
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            int x0 = p.getBlockX(), z0 = p.getBlockZ();
            int g = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
            o[0] = x0; o[1] = g; o[2] = z0;
            // the emitter alone on flat ground, no walls; first without power
            for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
                for (int dy = 0; dy <= 6; dy++) l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + dx, g + dy, z0 + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                l.setBlockAndUpdate(new net.minecraft.core.BlockPos(x0 + dx, g - 1, z0 + dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            }
            var at = new net.minecraft.core.BlockPos(x0 + 3, g, z0 + 3);
            l.setBlockAndUpdate(at, com.heliosphere.industry.habitat.Habitat.EMITTER.defaultBlockState());
            p.teleportTo(x0 + 0.5, g, z0 + 0.5);
            p.getInventory().clearContent();                       // no suit
            p.setHealth(p.getMaxHealth());
        });
        ctx.waitTicks(60);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var be = (com.heliosphere.industry.habitat.HabitatEmitterBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + 3, o[1], o[2] + 3));
            report.add("[info] habitat emitter without power: running " + l.getBlockState(be.getBlockPos()).getValue(com.heliosphere.industry.habitat.HabitatEmitterBlock.ACTIVE)
                    + ", breathable where the player stands " + com.heliosphere.core.env.Environment.breathable(l, net.minecraft.core.BlockPos.containing(p.getEyePosition())));
            be.setEnergy(be.capacity());
            p.setHealth(p.getMaxHealth());
        });
        ctx.waitTicks(40);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var be = (com.heliosphere.industry.habitat.HabitatEmitterBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + 3, o[1], o[2] + 3));
            var eye = net.minecraft.core.BlockPos.containing(p.getEyePosition());
            var out = new net.minecraft.core.BlockPos(o[0] + 3 + 36, o[1] + 1, o[2] + 3);
            var rim = new net.minecraft.core.BlockPos(o[0] + 3 + 30, o[1] + 1, o[2] + 3);
            report.add("[info] habitat at radius 30: breathable " + com.heliosphere.core.env.Environment.breathable(l, rim) + ", charge " + be.energy());
            report.add(String.format("[info] habitat emitter on the Moon (powered, no walls): %d columns inside, running %s; inside: breathable %s, %.0f C, gravity x%.3f (player %.4f); outside: breathable %s, %.0f C, moon gravity %.3f; health %.0f",
                    be.volume(), l.getBlockState(be.getBlockPos()).getValue(com.heliosphere.industry.habitat.HabitatEmitterBlock.ACTIVE),
                    com.heliosphere.core.env.Environment.breathable(l, eye), com.heliosphere.core.env.Environment.temperatureC(l, eye),
                    p.getGravity() / 0.08, p.getGravity(), com.heliosphere.core.env.Environment.breathable(l, out), com.heliosphere.core.env.Environment.temperatureC(l, out),
                    com.heliosphere.core.env.Environment.gravity(l), p.getHealth()));
        });
        look(ctx, 45, 20);
        ctx.waitTicks(10);
        shot(ctx, "habitat_inside");
        // species transplant: a cow outside the ring suffocates; taken into the capsule and let out inside, it lives
        java.util.UUID[] cow = new java.util.UUID[1];
        server(sp, s -> {
            var l = player(s).level();
            var c = net.minecraft.world.entity.EntityType.COW.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            int cx = o[0] + 45, cy = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, o[2]);
            c.snapTo(cx + 0.5, cy, o[2] + 0.5, 0, 0); c.setCustomName(net.minecraft.network.chat.Component.literal("Bessie")); l.addFreshEntity(c);
            cow[0] = c.getUUID();
        });
        ctx.waitTicks(120);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var c = (net.minecraft.world.entity.LivingEntity) l.getEntity(cow[0]);
            float outside = c == null ? -1 : c.getHealth();
            var capsule = new net.minecraft.world.item.ItemStack(com.heliosphere.industry.habitat.Habitat.CAPSULE);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, capsule);
            var r = capsule.interactLivingEntity(p, c, net.minecraft.world.InteractionHand.MAIN_HAND);
            boolean full = com.heliosphere.industry.habitat.BioCapsuleItem.full(p.getMainHandItem());
            var at = new net.minecraft.core.BlockPos(o[0] - 2, o[1] - 1, o[2] - 2);
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at).add(0, 0.5, 0), net.minecraft.core.Direction.UP, at, false);
            var r2 = p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
            var back = l.getEntitiesOfClass(net.minecraft.world.entity.animal.cow.Cow.class, new net.minecraft.world.phys.AABB(o[0] - 6, o[1] - 2, o[2] - 6, o[0] + 6, o[1] + 4, o[2] + 6));
            report.add("[info] capsule: cow outside the ring after 6 s health " + outside + "/10; taken " + r + " removed " + (c != null && c.isRemoved()) + " capsule full " + full
                    + "; let out " + r2 + " inside: " + back.size() + " cow(s) named " + (back.isEmpty() ? "-" : back.get(0).getName().getString()) + " health " + (back.isEmpty() ? -1 : back.get(0).getHealth()));
            if (!back.isEmpty()) cow[0] = back.get(0).getUUID();
        });
        ctx.waitTicks(120);
        server(sp, s -> {
            var c = (net.minecraft.world.entity.LivingEntity) player(s).level().getEntity(cow[0]);
            report.add("[info] capsule: the cow 6 s inside the ring: health " + (c == null ? -1 : c.getHealth()) + ", breathable " + com.heliosphere.core.env.Environment.breathable(c.level(), net.minecraft.core.BlockPos.containing(c.getEyePosition())));
        });
        // jump: how high on the Moon's surface, inside the field (client-side physics)
        // the power cut: the field drops
        server(sp, s -> {
            var l = player(s).level();
            ((com.heliosphere.industry.habitat.HabitatEmitterBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + 3, o[1], o[2] + 3))).setEnergy(0);
        });
        ctx.waitTicks(20);
        server(sp, s -> {
            ServerPlayer p = player(s);
            var l = p.level();
            var be = (com.heliosphere.industry.habitat.HabitatEmitterBlockEntity) l.getBlockEntity(new net.minecraft.core.BlockPos(o[0] + 3, o[1], o[2] + 3));
            report.add("[info] habitat out of power: volume " + be.volume() + ", breathable inside " + com.heliosphere.core.env.Environment.breathable(l, net.minecraft.core.BlockPos.containing(p.getEyePosition()))
                    + ", player gravity x" + String.format("%.3f", p.getGravity() / 0.08));
        });
        cmd(sp, "gamemode creative @a");
        cmd(sp, "execute in minecraft:overworld run tp @p 0 120 0");
        ctx.waitTicks(40);
    }

    private static void cmd(TestSingleplayerContext sp, String c) { sp.getServer().runCommand(c); }
    private static void server(TestSingleplayerContext sp, Consumer<MinecraftServer> r) { sp.getServer().runOnServer(r::accept); }
    private static ServerPlayer player(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); }

    private static void look(ClientGameTestContext ctx, float yaw, float pitch) {
        ctx.runOnClient(mc -> { if (mc.player != null) { mc.player.setYRot(yaw); mc.player.setXRot(pitch); } });
        ctx.waitTicks(2);
    }

    private void shot(ClientGameTestContext ctx, String name) {
        try { ctx.takeScreenshot(name); report.add("[ok] " + name); }
        catch (Throwable t) { report.add("[FAIL] " + name + " " + t); }
    }
}
