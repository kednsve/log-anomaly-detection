package com.hzk.loganomaly.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hzk.loganomaly.common.constant.*;
import com.hzk.loganomaly.entity.AccessLog;
import com.hzk.loganomaly.entity.Alert;
import com.hzk.loganomaly.mapper.AccessLogMapper;
import com.hzk.loganomaly.rule.IpFeature;
import com.hzk.loganomaly.rule.ModelIpSummary;
import com.hzk.loganomaly.rule.RuleHit;
import com.hzk.loganomaly.service.AccessLogService;
import com.hzk.loganomaly.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleResultWriter {

    private final AccessLogService accessLogService;
    private final AlertService alertService;
    private final AccessLogMapper accessLogMapper;

    /**
     * 写回
     *
     * @param taskId     uploadTaskId
     * @param hitMap     命中规则
     * @param featureMap 特征map
     */
    @Transactional(rollbackFor = Exception.class)
    public void write(
            Long taskId,
            Map<String, List<RuleHit>> hitMap,
            Map<String, IpFeature> featureMap
    ) {
        // 重置规则判断标记
        accessLogService.update(new LambdaUpdateWrapper<AccessLog>()
                                        .eq(AccessLog::getUploadTaskId, taskId)
                                        .set(AccessLog::getRuleAbnormal, DetectResult.NORMAL.getCode())
                                        .set(AccessLog::getRuleType, null)
                                        .setSql("final_abnormal = model_abnormal")
        );
        // both 回退到 model：同时用访问日志中保存的模型结果恢复模型层告警内容
        List<Alert> bothAlerts = alertService.list(new LambdaQueryWrapper<Alert>()
                                                          .eq(Alert::getTaskId, taskId)
                                                          .eq(Alert::getAlertSource, AlertSource.BOTH.getSource()));
        if (!bothAlerts.isEmpty()) {
            Map<String, ModelIpSummary> modelInfo = accessLogMapper.selectModelAbnormalSummary(taskId)
                                                                   .stream()
                                                                   .collect(Collectors.toMap(
                                                                           ModelIpSummary::getIp,
                                                                           m -> m
                                                                   ));
            for (Alert alert : bothAlerts) {
                ModelIpSummary info = modelInfo.get(alert.getIp());
                alert.setAlertSource(AlertSource.MODEL.getSource());
                alert.setAlertType("模型检测异常");
                if (info != null && info.getModelScore() != null) {
                    alert.setDescription(String.format(
                            "Isolation Forest 判定为异常，异常分数 %.4f",
                            info.getModelScore()
                    ));
                } else {
                    alert.setDescription("Isolation Forest 判定为异常");
                }
                if (info != null && info.getLastAccessTime() != null) {
                    alert.setTriggerTime(info.getLastAccessTime());
                }
                alertService.updateById(alert);
            }
        }
        //  删除单 rule 警告
        alertService.remove(new LambdaQueryWrapper<Alert>()
                                    .eq(Alert::getTaskId, taskId)
                                    .eq(Alert::getAlertSource, AlertSource.RULE.getSource())
        );

        //  规则命中的IP 写入规则检测结果和警告
        //  警告只剩下模型警告
        Map<String, Alert> modelAlerts = alertService
                .list(new LambdaQueryWrapper<Alert>().eq(Alert::getTaskId, taskId))
                .stream()
                .collect(Collectors.toMap(Alert::getIp, a -> a));

        List<Alert> inserts = new ArrayList<>();
        List<Alert> updates = new ArrayList<>();
        for (Map.Entry<String, List<RuleHit>> entry : hitMap.entrySet()) {
            String ip = entry.getKey();
            List<RuleHit> hits = entry.getValue();

            String ruleType = hits.stream()
                                  .map(RuleHit::type)
                                  .collect(Collectors.joining(","));

            accessLogService.update(new LambdaUpdateWrapper<AccessLog>()
                                            .eq(AccessLog::getUploadTaskId, taskId)
                                            .eq(AccessLog::getIp, ip)
                                            .set(AccessLog::getRuleAbnormal, DetectResult.ABNORMAL.getCode())
                                            .set(AccessLog::getRuleType, ruleType)
                                            .set(AccessLog::getFinalAbnormal, DetectResult.ABNORMAL.getCode())
            );

            String alertType = ruleType.length() > 50 ? "多规则命中" : ruleType;

            String description = hits.stream()
                                     .map(RuleHit::description)
                                     .collect(Collectors.joining("；"));
            if (description.length() > 500) {
                description = description.substring(0, 497) + "...";
            }

            Alert existing = modelAlerts.get(ip);
            if (existing != null) {
                // 升级到 both
                existing.setAlertSource(AlertSource.BOTH.getSource());
                existing.setAlertType(alertType);
                existing.setDescription(description);
                existing.setTriggerTime(featureMap.get(ip).getLastAccessTime());
                updates.add(existing);
            } else {
                Alert alert = new Alert();
                alert.setTaskId(taskId);
                alert.setIp(ip);
                alert.setAlertType(alertType);
                alert.setAlertSource(AlertSource.RULE.getSource());
                alert.setDescription(description);
                alert.setTriggerTime(featureMap.get(ip).getLastAccessTime());
                alert.setStatus(AlertStatus.UNPROCESSED.getCode());
                inserts.add(alert);
            }
        }
        if (!inserts.isEmpty()) {
            alertService.saveBatch(inserts);
        }
        if (!updates.isEmpty()) {
            alertService.updateBatchById(updates);
        }

        log.info(
                "任务 {} 规则写回完成：命中 IP {} 个，告警 {} 条",
                taskId, hitMap.size(), inserts.size()+ updates.size()
        );
    }
}
