package com.pvz.core;

/** 游戏整体状态。 */
public enum GameState {
    READY,     // 准备中
    RUNNING,   // 进行中
    GAME_OVER, // 失败（僵尸进屋）
    WON        // 胜利（守住草坪）
}
