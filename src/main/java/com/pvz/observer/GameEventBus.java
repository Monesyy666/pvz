package com.pvz.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 游戏事件总线 —— 观察者模式中的 Subject（被观察者）。
 *
 * 维护观察者列表，游戏内发生事件时广播通知。UI、计分等观察者只需订阅即可。
 */
public class GameEventBus {

    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();

    public void attach(GameEventListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void detach(GameEventListener listener) {
        listeners.remove(listener);
    }

    public void notify(GameEvent event, Object data) {
        for (GameEventListener listener : listeners) {
            listener.onEvent(event, data);
        }
    }
}
