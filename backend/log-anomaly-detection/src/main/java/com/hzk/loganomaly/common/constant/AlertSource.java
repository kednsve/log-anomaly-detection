package com.hzk.loganomaly.common.constant;

import lombok.Getter;

/**
 * 告警来源，对应 alert.alert_source
 */
@Getter
public enum AlertSource {
    RULE("rule"),
    MODEL("model"),
    BOTH("both");

    private final String source;

    AlertSource(String source) {
        this.source = source;
    }
}
