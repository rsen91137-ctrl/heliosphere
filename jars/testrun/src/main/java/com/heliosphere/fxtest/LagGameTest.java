package com.heliosphere.fxtest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Server lag profile on a copy of a real save (-Ponly=lag, the save in run-fx/saves/&lt;heliosphere.test.save&gt;): the
 * player stands at each site in survival (made invulnerable) while the machines and everything else run; the server's
 * tick time is logged every second and a JFR CPU sample recording is written per site (run-fx/lag-&lt;site&gt;.jfr).
 */
public class LagGameTest implements FabricClientGameTest {
    private final List<String> report = new ArrayList<>();

    @Override
    public void runTest(ClientGameTestContext ctx) {
        String only = System.getProperty("heliosphere.test.only");
        if (only == null || !only.startsWith("lag")) return;
        String save = System.getProperty("heliosphere.test.save", "lagworld");
        int seconds = Integer.getInteger("heliosphere.test.seconds", 60);
        ctx.runOnClient(mc -> mc.createWorldOpenFlows().openWorld(save, () -> {}));
        boolean in = false;
        for (int i = 0; i < 360 && !in; i++) {
            ctx.waitTicks(10);
            if (ctx.computeOnClient(mc -> mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen))
                ctx.clickScreenButton("selectWorld.backupJoinSkipButton");                       // "experimental settings": go on
            in = ctx.computeOnClient(mc -> mc.player != null && mc.level != null && mc.getSingleplayerServer() != null && mc.screen == null);
            if (i % 30 == 29) { String s = ctx.computeOnClient(mc -> String.valueOf(mc.screen)); report.add("[info] waiting, screen " + s); }
        }
        if (!in) { report.add("[FAIL] the save did not open"); ctx.takeScreenshot("lag_stuck"); write(); return; }
        report.add("[info] save opened");
        String[][] sites = {{"base", "minecraft:overworld", "1145.5", "-24", "1415.5"}, {"moon", "heliosphere:moon", "6888.5", "70", "-185.5"},
                {"endfarm", "minecraft:the_end", "1058.5", "62", "71.5"}};
        for (String[] site : sites) {
            run(ctx, "execute in " + site[1] + " run tp @p " + site[2] + " " + site[3] + " " + site[4]);
            run(ctx, "gamemode survival @p");
            run(ctx, "effect give @p slow_falling infinite 0 true");
            run(ctx, "effect give @p resistance infinite 255 true");
            run(ctx, "effect give @p saturation infinite 255 true");
            run(ctx, "effect give @p regeneration infinite 5 true");
            ctx.waitTicks(300);                                              // chunks load, things wake up
            census(ctx, site[0] + " start");
            jdk.jfr.Recording rec = new jdk.jfr.Recording();
            rec.enable("jdk.ExecutionSample").withPeriod(Duration.ofMillis(10));
            rec.start();
            long[] worst = {0}; double sum = 0; int n = 0;
            for (int s = 0; s < seconds; s++) {
                ctx.waitTicks(20);
                double mspt = ctx.computeOnClient(mc -> mc.getSingleplayerServer().getAverageTickTimeNanos() / 1e6);
                sum += mspt; n++;
                if (mspt > worst[0]) worst[0] = (long) mspt;
                if (s % 10 == 9) report.add(String.format("[info] %s t=%ds average tick %.1f ms", site[0], s + 1, mspt));
            }
            rec.stop();
            try { rec.dump(Path.of("lag-" + site[0] + ".jfr")); } catch (Exception e) { report.add("[FAIL] jfr " + e); }
            rec.close();
            report.add(String.format("[info] %s: mean tick %.1f ms over %d s, worst second %d ms", site[0], sum / Math.max(1, n), n, worst[0]));
            census(ctx, site[0] + " end");
            ctx.takeScreenshot("lag_" + site[0]);
        }
        ctx.runOnClient(mc -> mc.disconnectWithSavingScreen());
        ctx.waitTicks(100);
        ctx.runOnClient(mc -> mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen()));
        ctx.waitTicks(20);
        write();
    }

    private static void run(ClientGameTestContext ctx, String cmd) {
        ctx.runOnClient(mc -> {
            MinecraftServer s = mc.getSingleplayerServer();
            s.execute(() -> s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), cmd));
        });
        ctx.waitTicks(2);
    }

    /** Entities loaded in each level, by type (top ones), and block entities ticking. */
    private void census(ClientGameTestContext ctx, String label) {
        // the test harness runs the client and the server in lockstep, so the server's state can be read from here
        String line = ctx.computeOnClient(mc -> {
            MinecraftServer s = mc.getSingleplayerServer();
            StringBuilder b = new StringBuilder();
            for (ServerLevel l : s.getAllLevels()) {
                Map<String, Integer> c = new TreeMap<>();
                int total = 0;
                for (var e : l.getAllEntities()) { total++; c.merge(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum); }
                if (total == 0) continue;
                var top = c.entrySet().stream().sorted((x, z) -> z.getValue() - x.getValue()).limit(8).toList();
                b.append(" | ").append(l.dimension().identifier()).append(": ").append(total).append(" entities, ")
                        .append(l.getChunkSource().getLoadedChunksCount()).append(" chunks ").append(top);
            }
            ServerPlayer p = s.getPlayerList().getPlayers().get(0);
            b.append(" | player ").append(p.level().dimension().identifier()).append(' ').append(p.blockPosition()).append(" hp ").append(p.getHealth());
            return b.toString();
        });
        report.add("[info] " + label + line);
    }

    private void write() {
        try { Files.write(Path.of("lag-test-report.txt"), report); } catch (Exception ignored) {}
    }
}
