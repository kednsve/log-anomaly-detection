package com.hzk.loganomaly.dto;

import com.hzk.loganomaly.common.constant.DetectMode;
import lombok.Data;

@Data
public class DetectDTO {
    private Long id;
    private DetectMode mode;
}
