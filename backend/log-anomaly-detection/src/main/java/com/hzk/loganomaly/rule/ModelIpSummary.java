package com.hzk.loganomaly.rule;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ModelIpSummary {
    /**
     * ip
     */
    private String ip;
    /**
     * 模型异常分数
     */
    private Double modelScore;
    /**
     * 最后访问时间
     */
    private LocalDateTime lastAccessTime;
}
