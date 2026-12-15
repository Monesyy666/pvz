package com.pvz.core;

import com.pvz.config.GameConfig;
import com.pvz.damage.ArmorHandler;
import com.pvz.damage.DamageContext;
import com.pvz.damage.DamageHandler;
import com.pvz.damage.HealthHandler;
import com.pvz.damage.SlowHandler;
import com.pvz.factory.BucketheadZombieFactory;
import com.pvz.factory.ConeheadZombieFactory;
import com.pvz.factory.NormalZombieFactory;
import com.pvz.factory.PlantFactory;
import com.pvz.factory.PlantType;
import com.pvz.factory.ZombieFactory;
import com.pvz.model.plant.Plant;
import com.pvz.model.zombie.Zombie;
import com.pvz.observer.GameEvent;
import com.pvz.observer.GameEventBus;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * 游戏总控 —— 单例模式。
 *
 * 作为整个游戏的“中介者”与调度中心：管理所有实体、推进游戏循环、
 * 处理碰撞与伤害、生成波次、判定胜负。各实体之间不直接互相调用，
 * 而是通过 GameManager 协作（迪米特法则 LoD）。
 */
public class GameManager {

    private static final GameManager INSTANCE = new GameManager();

    private final Lawn lawn = new Lawn();
    private final List<Plant> plants = new ArrayList<>();
    private final List<Zombie> zombies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Sun> suns = new ArrayList<>();

    private final GameEventBus eventBus = new GameEventBus();
    private final SunManager sunManager = SunManager.getInstance();

    /** 伤害责任链：减速 → 护甲 → 生命。 */
    private final DamageHandler damageChain;

    private final Random random = new Random();

    private GameState state = GameState.READY;
    private int score = 0;
    private int currentWave = 0;        // 当前波次（0 表示尚未开始）
    private boolean waveInProgress = false;
    private long waveBreakUntilMs = 0;  // 下一波允许开始的时间
    private long lastSkySunMs = 0;

    private GameManager() {
        DamageHandler health = new HealthHandler();
        DamageHandler armor = new ArmorHandler();
        DamageHandler slow = new SlowHandler();
        slow.setNext(armor);
        armor.setNext(health);
        this.damageChain = slow;
    }

    /** 单例访问点。 */
    public static GameManager getInstance() {
        return INSTANCE;
    }

    // ===== 访问器 =====
    public Lawn getLawn() { return lawn; }
    public List<Plant> getPlants() { return plants; }
    public List<Zombie> getZombies() { return zombies; }
    public List<Projectile> getProjectiles() { return projectiles; }
    public List<Sun> getSuns() { return suns; }
    public GameEventBus getEventBus() { return eventBus; }
    public SunManager getSunManager() { return sunManager; }
    public GameState getState() { return state; }
    public int getScore() { return score; }
    public int getCurrentWave() { return currentWave; }

    // ===== 生命周期 =====
    /** 开始新一局。 */
    public void start() {
        state = GameState.RUNNING;
        currentWave = 0;
        waveInProgress = false;
        waveBreakUntilMs = 0;
        lastSkySunMs = 0;
        // 第一波由 advanceWaves 在首个更新帧自动触发
    }

    /** 清空重来。 */
    public void reset() {
        plants.clear();
        zombies.clear();
        projectiles.clear();
        suns.clear();
        for (int r = 0; r < GameConfig.ROWS; r++) {
            for (int c = 0; c < GameConfig.COLS; c++) {
                lawn.removePlant(r, c);
            }
        }
        sunManager.reset();
        state = GameState.READY;
        score = 0;
        currentWave = 0;
        waveInProgress = false;
        waveBreakUntilMs = 0;
    }

    // ===== 种植 =====
    /** 尝试在指定格种植物，成功返回 true。 */
    public boolean plant(PlantType type, int row, int col) {
        if (state != GameState.RUNNING) return false;
        if (!lawn.canPlant(row, col)) return false;
        Plant plant = PlantFactory.createPlant(type, row, col);
        if (!sunManager.spend(plant.getCost())) return false; // 阳光不足
        if (!lawn.placePlant(row, col, plant)) return false;
        plants.add(plant);
        eventBus.notify(GameEvent.PLANT_PLANTED, plant);
        return true;
    }

    // ===== 生成 =====
    public void spawnProjectile(Projectile projectile) {
        projectiles.add(projectile);
        eventBus.notify(GameEvent.PROJECTILE_FIRED, projectile);
    }

    public void spawnSun(Sun sun) {
        suns.add(sun);
    }

    // ===== 伤害 =====
    /** 对僵尸造成伤害（走责任链：减速 → 护甲 → 生命）。 */
    public void dealDamage(Zombie target, double amount, boolean slowing) {
        damageChain.handle(new DamageContext(target, amount, slowing));
    }

    /** 以 (centerRow, centerCol) 为中心、radius 为半径的范围伤害（樱桃炸弹）。 */
    public void applyAreaDamage(int centerRow, int centerCol, double damage, int radius) {
        for (Zombie z : zombies) {
            if (z.isDead()) continue;
            int zRow = z.getRow();
            int zCol = (int) (z.getX() / GameConfig.CELL_WIDTH);
            if (Math.abs(zRow - centerRow) <= radius && Math.abs(zCol - centerCol) <= radius) {
                dealDamage(z, damage, false);
            }
        }
    }

    // ===== 事件回调 =====
    /** 僵尸到达房子左端 → 失败。 */
    public void onZombieReachedHouse() {
        if (state == GameState.RUNNING) {
            state = GameState.GAME_OVER;
            eventBus.notify(GameEvent.GAME_OVER, null);
        }
    }

    /** 玩家收集阳光。 */
    public void collectSun(Sun sun) {
        if (sun.isCollected()) return;
        sun.collect();
        sunManager.add(sun.getValue());
        eventBus.notify(GameEvent.SUN_COLLECTED, sun);
    }

    // ===== 波次 =====
    private void spawnWave(int wave) {
        boolean isFinal = wave == GameConfig.TOTAL_WAVES;
        int baseCount = 2 + wave;                        // 每波僵尸数量随波次增加
        int count = isFinal ? baseCount + 5 : baseCount; // 最后一波是「大波」
        for (int i = 0; i < count; i++) {
            int row = random.nextInt(GameConfig.ROWS);
            double x = GameConfig.SCENE_WIDTH + 40 + random.nextInt(200);
            Zombie zombie = pickFactory(wave).createZombie(row, x);
            zombies.add(zombie);
            eventBus.notify(GameEvent.ZOMBIE_SPAWNED, zombie);
        }
    }

    /** 按波次选择僵尸工厂（越往后越强）。 */
    private ZombieFactory pickFactory(int wave) {
        double ratio = (double) wave / GameConfig.TOTAL_WAVES;
        if (ratio < 0.3) return new NormalZombieFactory();
        if (ratio < 0.6) return random.nextBoolean() ? new NormalZombieFactory() : new ConeheadZombieFactory();
        return switch (random.nextInt(3)) {
            case 0 -> new NormalZombieFactory();
            case 1 -> new ConeheadZombieFactory();
            default -> new BucketheadZombieFactory();
        };
    }

    /** 波次推进：当前波清空后，间隔一段时间进入下一波。 */
    private void advanceWaves(long nowMs) {
        if (waveInProgress) {
            if (!zombies.isEmpty()) return; // 当前波尚未清空
            waveInProgress = false;
            if (currentWave < GameConfig.TOTAL_WAVES) {
                waveBreakUntilMs = nowMs + GameConfig.WAVE_BREAK_MS;
            }
        } else {
            if (currentWave >= GameConfig.TOTAL_WAVES) return; // 全部波次已清空
            if (nowMs >= waveBreakUntilMs) {
                currentWave++;
                spawnWave(currentWave);
                waveInProgress = true;
            }
        }
    }

    private void spawnSkySun() {
        int col = random.nextInt(GameConfig.COLS);
        double x = col * GameConfig.CELL_WIDTH + GameConfig.CELL_WIDTH / 2.0;
        double targetY = GameConfig.LAWN_TOP
                + random.nextInt(GameConfig.ROWS) * GameConfig.CELL_HEIGHT
                + GameConfig.CELL_HEIGHT / 2.0;
        spawnSun(new Sun(x, 0, targetY, GameConfig.SUN_VALUE));
    }

    // ===== 游戏循环 =====
    public void update(long nowMs, long deltaMs) {
        if (state != GameState.RUNNING) return;

        // 1. 天空阳光掉落
        if (nowMs - lastSkySunMs >= GameConfig.SKY_SUN_INTERVAL_MS) {
            spawnSkySun();
            lastSkySunMs = nowMs;
        }
        for (Sun s : suns) s.update(deltaMs);
        suns.removeIf(Sun::isCollected);

        // 2. 植物更新（生产阳光 / 攻击）
        for (Plant p : plants) p.update(this, nowMs, deltaMs);

        // 3. 子弹飞行与命中
        for (Projectile p : projectiles) p.update(deltaMs);
        checkProjectileHits();

        // 4. 僵尸移动 / 啃食
        for (Zombie z : zombies) z.update(this, nowMs, deltaMs);
        checkZombieEating();

        // 5. 清理死亡实体
        cleanupDead();

        // 6. 波次推进（当前波清空 → 间隔 → 下一波）
        advanceWaves(nowMs);

        // 7. 胜负判定：清空最后一波即胜利
        if (state == GameState.RUNNING && currentWave >= GameConfig.TOTAL_WAVES && zombies.isEmpty()) {
            state = GameState.WON;
            eventBus.notify(GameEvent.GAME_WON, null);
        }
    }

    private void checkProjectileHits() {
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();
            if (!p.isAlive()) {
                it.remove();
                continue;
            }
            // 命中本行最靠左（最接近房子）的僵尸
            Zombie target = null;
            double bestX = Double.MAX_VALUE;
            for (Zombie z : zombies) {
                if (z.isDead() || z.getRow() != p.getRow()) continue;
                if (p.getX() >= z.getX() - 10 && z.getX() < bestX) {
                    target = z;
                    bestX = z.getX();
                }
            }
            if (target != null) {
                dealDamage(target, p.getDamage(), p.isSlowing());
                it.remove();
            }
        }
    }

    /** 为每个僵尸寻找其正前方要啃食的植物。 */
    private void checkZombieEating() {
        for (Zombie z : zombies) {
            if (z.isDead()) continue;
            z.setEatingTarget(findPlantAhead(z));
        }
    }

    private Plant findPlantAhead(Zombie z) {
        int row = z.getRow();
        Plant result = null;
        for (int c = 0; c < GameConfig.COLS; c++) {
            Plant p = lawn.getPlant(row, c);
            if (p != null && p.isAlive()) {
                double plantRight = (c + 1) * GameConfig.CELL_WIDTH;
                if (z.getX() <= plantRight) {
                    if (result == null || c > result.getCol()) {
                        result = p;
                    }
                }
            }
        }
        return result;
    }

    private void cleanupDead() {
        Iterator<Plant> pit = plants.iterator();
        while (pit.hasNext()) {
            Plant p = pit.next();
            if (!p.isAlive()) {
                lawn.removePlant(p.getRow(), p.getCol());
                pit.remove();
                eventBus.notify(GameEvent.PLANT_REMOVED, p);
            }
        }
        Iterator<Zombie> zit = zombies.iterator();
        while (zit.hasNext()) {
            Zombie z = zit.next();
            if (z.isDead()) {
                score += z.scoreValue(); // 击杀得分
                zit.remove();
                eventBus.notify(GameEvent.ZOMBIE_KILLED, z);
            }
        }
    }
}
