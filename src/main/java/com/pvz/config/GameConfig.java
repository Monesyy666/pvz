package com.pvz.config;

/**
 * 游戏全局常量配置。
 *
 * 把散落的“魔法数字”集中在此，修改数值无需改动业务逻辑 —— 体现
 * 单一职责原则(SRP) 与 开闭原则(OCP)：新增/调整参数只改配置，不改代码。
 */
public final class GameConfig {

    private GameConfig() {}

    // ===== 草坪网格 =====
    public static final int ROWS = 5;
    public static final int COLS = 9;
    public static final int CELL_WIDTH = 100;
    public static final int CELL_HEIGHT = 100;
    /** 顶部工具栏高度（像素） */
    public static final int LAWN_TOP = 100;
    public static final int SCENE_WIDTH = COLS * CELL_WIDTH;                 // 900
    public static final int SCENE_HEIGHT = LAWN_TOP + ROWS * CELL_HEIGHT;    // 600

    // ===== 植物 =====
    public static final int SUNFLOWER_COST = 50;
    public static final int PEASHOOTER_COST = 100;
    public static final int SNOWPEA_COST = 175;
    public static final int WALLNUT_COST = 50;
    public static final int CHERRYBOMB_COST = 150;

    public static final double PLANT_HP = 300;
    public static final double WALLNUT_HP = 4000;
    public static final double CHERRYBOMB_HP = 100;
    public static final int CHERRYBOMB_DAMAGE = 1800;
    public static final int CHERRYBOMB_FUSE_MS = 1200;
    /** 爆炸半径（格），1 表示 3×3 */
    public static final int CHERRYBOMB_RADIUS = 1;

    // ===== 子弹 =====
    public static final int PEA_DAMAGE = 20;
    public static final double PEA_SPEED = 260.0;     // 像素/秒
    public static final int PEA_COOLDOWN_MS = 1500;   // 射击间隔
    public static final int SLOW_DURATION_MS = 3000;  // 寒冰减速时长
    public static final double SLOW_FACTOR = 0.5;     // 减速后的速度倍率

    // ===== 阳光 =====
    public static final int SUN_VALUE = 25;
    public static final int INITIAL_SUN = 150;
    public static final int SUNFLOWER_PRODUCE_INTERVAL_MS = 8000;
    public static final int SKY_SUN_INTERVAL_MS = 7000;
    public static final double SUN_FALL_SPEED = 60.0; // 像素/秒

    // ===== 僵尸 =====
    public static final double ZOMBIE_SPEED = 12.0;   // 像素/秒
    public static final double ZOMBIE_EAT_DPS = 100.0; // 每秒啃食伤害
    public static final int NORMAL_ZOMBIE_HP = 200;
    public static final int CONE_ARMOR = 200;
    public static final int BUCKET_ARMOR = 800;

    // 击杀僵尸得分
    public static final int NORMAL_ZOMBIE_SCORE = 100;
    public static final int CONE_ZOMBIE_SCORE = 150;
    public static final int BUCKET_ZOMBIE_SCORE = 250;

    // ===== 波次 / 胜负 =====
    public static final int TOTAL_WAVES = 10;         // 总波次（清空最后一波即胜利）
    public static final long WAVE_BREAK_MS = 3000;    // 一波清空后到下一波的间隔
}
