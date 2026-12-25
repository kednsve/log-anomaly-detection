package com.hzk.loganomaly.common.constant;

import lombok.Getter;

/**
 * 检测模式
 */
@Getter
public enum DetectMode {
    /**
     * 规则检测
     */
    RULE("RULE"),
    /**
     * 模型检测
     */
    MODEL("MODEL"),
    /**
     * 规则 + 模型检测
     */
    ALL("ALL");

    private final String mode;

    DetectMode(String mode) {
        this.mode = mode;
    }

}
