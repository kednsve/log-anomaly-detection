package com.hzk.loganomaly.common.constant;

import lombok.Getter;

/**
 * 检测状态，对应 upload_task.rule_detect / model_detect
 */
@Getter
public enum DetectState {
    /**
     * 未检测
     */
    NOT_DETECTED(0, "未检测"),
    /**
     * 检测中
     */
    DETECTING(1, "检测中"),
    /**
     * 成功
     */
    SUCCESS(2, "成功"),
    /**
     * 失败
     */
    FAILED(3, "失败");

    private final int code;
    private final String description;

    DetectState(int code, String description) {
        this.code = code;
        this.description = description;
    }

}
