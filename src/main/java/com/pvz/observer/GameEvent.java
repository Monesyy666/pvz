package com.pvz.observer;

/** 游戏事件类型。 */
public enum GameEvent {
    SUN_COLLECTED,   // 收集到阳光
    PLANT_PLANTED,   // 种植植物
    PLANT_REMOVED,   // 植物被移除（死亡/爆炸）
    ZOMBIE_SPAWNED,  // 僵尸出现
    ZOMBIE_KILLED,   // 僵尸被击杀
    PROJECTILE_FIRED,// 发射子弹
    GAME_OVER,       // 失败
    GAME_WON         // 胜利
}
