package com.pvz.damage;

/**
 * 伤害处理器 —— 责任链模式中的 Handler（抽象处理者）。
 *
 * 每个处理者只负责伤害流程中的一环，处理完后把请求传给下一个处理者。
 */
public interface DamageHandler {

    /** 设置下一个处理者。 */
    void setNext(DamageHandler next);

    /** 处理伤害请求。 */
    void handle(DamageContext ctx);
}
