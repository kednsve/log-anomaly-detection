package com.hzk.loganomaly.common.constant;

import lombok.Getter;

/**
 * 任务上传状态
 */
@Getter
public enum UploadStatus {
    UPLOADING(0, "上传中"),
    SUCCESS(1, "上传成功"),
    FAIL(2, "上传失败");

    private final int code;
    private final String desc;

    UploadStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
