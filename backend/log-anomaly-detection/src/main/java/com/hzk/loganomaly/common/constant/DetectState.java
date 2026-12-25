package com.hzk.loganomaly.common.constant;

import lombok.Getter;

/**
 * 检测状态
 */
@Getter
public enum DetectState {
    NOT_DETECTED(0, "未检测"),
    DETECTING(1, "检测中"),
    SUCCESS(2, "成功"),
    FAILED(3, "失败");

    private final int code;
    private final String desc;

    DetectState(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
