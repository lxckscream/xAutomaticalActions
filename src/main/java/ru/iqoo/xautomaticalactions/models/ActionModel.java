package ru.iqoo.xautomaticalactions.models;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.iqoo.xautomaticalactions.XAutomaticalActions;

import java.util.Arrays;
import java.util.List;

public final class ActionModel {
    private final Action action;
    private String value;

    private final long delay;
    private long floatingDelay;

    private BukkitRunnable task;
    private boolean stopped;
    private boolean paused;

    private boolean replay;

    private final XAutomaticalActions plugin;

    public ActionModel(Action action, String value, long delay, boolean replay, XAutomaticalActions plugin) {
        this.action = action;
        this.plugin = plugin;
        this.replay = replay;
        this.value = value;
        this.delay = delay;

        this.task = new BukkitRunnable() {
            @Override
            public void run() {
                if (floatingDelay <= 0) {
                    switch (action) {
                        case CONSOLE:
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), value);
                            break;
                        case BROADCAST:
                            String[] strings = value.split("%nl%");
                            Arrays.asList(strings).forEach(string -> {
                                Component component = Component.text(ChatColor.translateAlternateColorCodes('&', string));
                                Bukkit.broadcast(component);
                            });
                            break;
                    }

                    if (!replay) {
                        stop();
                    } else {
                        floatingDelay = delay;
                    }
                }
            }
        };
    }

    /**
     * Метод возобновляет планировщик с тем числом, при котором был приостановлен
     */
    public void resume() {
        if (paused && !stopped) {
            this.task.runTaskTimerAsynchronously(this.plugin, 20L, 20L);

            paused = false;
        }
    }

    /**
     * Метод останавливает планировщик, но при этом сохраняя время до выполнения действия
     */
    public void pause() {
        if (!paused) {
            this.task.cancel();

            paused = true;
        }
    }

    /**
     * Метод останавливает планировщик, сбрасывая оставшиеся время до выполнения действия
     */
    public void stop() {
        if (!stopped) {
            this.floatingDelay = delay;
            this.task.cancel();

            stopped = true;
        }
    }

    /**
     * Метод запускает планировщик
     */
    public void start() {
        if (stopped || paused) {
            this.task.runTaskTimerAsynchronously(this.plugin, 20L, 20L);

            stopped = false;
            paused = false;
        }
    }

    public void setFloatingDelay(long floatingDelay) {
        this.floatingDelay = floatingDelay;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public void setReplay(boolean replay) {
        this.replay = replay;
    }

    public void setStopped(boolean stopped) {
        this.stopped = stopped;
    }

    public void setTask(BukkitRunnable task) {
        this.task = task;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isReplay() {
        return replay;
    }

    public boolean isStopped() {
        return stopped;
    }

    public Action getAction() {
        return action;
    }

    public BukkitRunnable getTask() {
        return task;
    }

    public long getDelay() {
        return delay;
    }

    public long getFloatingDelay() {
        return floatingDelay;
    }

    public String getValue() {
        return value;
    }

    public XAutomaticalActions getPlugin() {
        return plugin;
    }

    public enum Action {
        CONSOLE,
        BROADCAST
    }
}
