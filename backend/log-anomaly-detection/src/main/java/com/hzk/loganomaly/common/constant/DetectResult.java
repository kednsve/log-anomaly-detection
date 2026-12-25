package com.hzk.loganomaly.common.constant;

import lombok.Getter;

@Getter
public enum DetectResult {
    NORMAL(0, "正常"),
    ABNORMAL(1, "异常");
    private final int code;
    private final String desc;

    DetectResult(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
