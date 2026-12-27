package com.hzk.loganomaly.service.Impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hzk.loganomaly.common.constant.UploadStatus;
import com.hzk.loganomaly.common.utils.ChkNotNull;
import com.hzk.loganomaly.common.utils.CsvUtil;
import com.hzk.loganomaly.dto.UploadTaskDTO;
import com.hzk.loganomaly.entity.AccessLog;
import com.hzk.loganomaly.entity.UploadTask;
import com.hzk.loganomaly.mapper.UploadTaskMapper;
import com.hzk.loganomaly.service.AccessLogService;
import com.hzk.loganomaly.service.UploadTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadTaskServiceImpl extends ServiceImpl<UploadTaskMapper, UploadTask> implements UploadTaskService {
    private final AccessLogService accessLogService;

    private static final int FAIL_DETAIL_MAX_LENGTH = 5000;

    /**
     * 上传任务创建
     *
     * @param fileName 文件名
     * @return 返回上传任务对象
     */
    @Override
    public UploadTask createTask(String fileName) {
        UploadTask uploadTask = new UploadTask();
        uploadTask.setFileName(fileName);
        uploadTask.setStatus(UploadStatus.UPLOADING.getCode());
        this.save(uploadTask);
        return uploadTask;
    }

    /**
     * 后台异步上传
     *
     * @param taskId 任务id
     * @param file   上传的文件
     */
    @Override
    @Async
    public void asyncUploadCSV(Long taskId, File file) {
        UploadTask uploadTask = null;
        try {
            uploadTask = this.getById(taskId);
            if (uploadTask == null) {
                log.error("上传任务不存在：{}", taskId);
                return;
            }
            CsvUtil.ParseResult parseResult;
            try (InputStream is = new FileInputStream(file)) {
                parseResult = CsvUtil.parse(is);
            }
            List<AccessLog> validLogs = parseResult.getValidLogs();

            if (!validLogs.isEmpty()) {
                accessLogService.saveLogs(validLogs, uploadTask.getId());
            }

            List<String> errors = new ArrayList<>(parseResult.getErrors());
            int total = errors.size();
            String failDetailJson = "[]";
            if (total != 0) {
                errors.add(0, "共" + total + "条错误");
                failDetailJson = JSON.toJSONString(errors);
                if ((failDetailJson.length() > FAIL_DETAIL_MAX_LENGTH && errors.size() > 1)) {
                    int keep = total;
                    while (failDetailJson.length() > FAIL_DETAIL_MAX_LENGTH && errors.size() > 1) {
                        errors.remove(keep);
                        keep--;
                        errors.set(0, "共" + total + "条错误，保留" + keep + "条");
                        failDetailJson = JSON.toJSONString(errors);
                    }
                }
            }
            uploadTask.setStatus(UploadStatus.SUCCESS.getCode());
            uploadTask.setTotalRows(parseResult.getTotalRows());
            uploadTask.setSuccessRows(validLogs.size());
            uploadTask.setFailRows(parseResult.getErrors().size());
            uploadTask.setFailDetail(failDetailJson);
            uploadTask.setFinishTime(LocalDateTime.now());
            this.updateById(uploadTask);

            log.info("文件 {} 解析完成，成功入库 {} 条", uploadTask.getFileName(), validLogs.size());

        } catch (Exception e) {
            log.error("异步导入文件失败：{}", e.getMessage(), e);
            if (uploadTask != null) {
                uploadTask.setStatus(UploadStatus.FAIL.getCode());
                uploadTask.setFailDetail(e.getMessage());
                uploadTask.setFinishTime(LocalDateTime.now());
                this.updateById(uploadTask);
            }
        } finally {
            if (file.exists() && file.delete()) {
                log.info("临时文件已清理：{}", file.getName());
            }
        }
    }

    /**
     * 分页查询
     *
     * @param uploadTaskDTO 查询条件
     * @return 返回page对象
     */
    @Override
    public Page<UploadTask> query(UploadTaskDTO uploadTaskDTO) {
        Page<UploadTask> page = new Page<>(uploadTaskDTO.getPageNum(), uploadTaskDTO.getPageSize());
        return this.page(
                page,
                new LambdaQueryWrapper<UploadTask>()
                        .eq(ChkNotNull.check(uploadTaskDTO.getId()), UploadTask::getId, uploadTaskDTO.getId())
                        .eq(
                                ChkNotNull.check(uploadTaskDTO.getStatus()),
                                UploadTask::getStatus,
                                uploadTaskDTO.getStatus()
                        )
                        .ge(
                                ChkNotNull.check(uploadTaskDTO.getStartUploadTime()),
                                UploadTask::getUploadTime,
                                uploadTaskDTO.getStartUploadTime()
                        )
                        .eq(
                                ChkNotNull.check(uploadTaskDTO.getRuleDetect()),
                                UploadTask::getRuleDetect,
                                uploadTaskDTO.getRuleDetect()
                        )
                        .eq(
                                ChkNotNull.check(uploadTaskDTO.getModelDetect()),
                                UploadTask::getModelDetect,
                                uploadTaskDTO.getModelDetect()
                        )
                        .le(
                                ChkNotNull.check(uploadTaskDTO.getEndUploadTime()),
                                UploadTask::getUploadTime,
                                uploadTaskDTO.getEndUploadTime()
                        )
                        .ge(
                                ChkNotNull.check(uploadTaskDTO.getStartFinishTime()),
                                UploadTask::getFinishTime,
                                uploadTaskDTO.getStartFinishTime()
                        )
                        .le(
                                ChkNotNull.check(uploadTaskDTO.getEndFinishTime()),
                                UploadTask::getFinishTime,
                                uploadTaskDTO.getEndFinishTime()
                        )
                        .like(
                                ChkNotNull.check(uploadTaskDTO.getFileName()),
                                UploadTask::getFileName,
                                uploadTaskDTO.getFileName()
                        )
                        .orderByDesc(UploadTask::getId)
        );
    }
}
