package com.hzk.loganomaly.common.constant;

import lombok.Getter;

@Getter
public enum AlertStatus {
    UNPROCESSED(0, "未处理"),
    PROCESSED(1, "已处理"),
    FALSE_ALARM(2, "误报");
    private final int code;
    private final String desc;

     AlertStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
