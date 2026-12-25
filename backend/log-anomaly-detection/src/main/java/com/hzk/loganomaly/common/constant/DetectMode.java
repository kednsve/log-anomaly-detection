package com.hzk.loganomaly.common.constant;

import lombok.Getter;

/**
 * 检测模式
 */
@Getter
public enum DetectMode {
    RULE("RULE"),
    MODEL("MODEL"),
    BOTH("BOTH");

    private final String mode;

    DetectMode(String mode) {
        this.mode = mode;
    }

}
