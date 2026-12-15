package com.pvz.observer;

/** 观察者模式中的 Observer（观察者）。 */
public interface GameEventListener {

    /** 收到事件通知。 */
    void onEvent(GameEvent event, Object data);
}
