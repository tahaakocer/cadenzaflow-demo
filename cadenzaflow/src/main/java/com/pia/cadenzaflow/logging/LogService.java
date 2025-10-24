package com.pia.cadenzaflow.logging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LogService {
    private final LogRepository logRepository;

    public LogService(LogRepository logRepository) {
        this.logRepository = logRepository;

    }
    private LogEntity dtoToEntity(LogDto logDto) {
        return LogEntity.builder()
                .activityId(logDto.getActivityId())
                .processInstanceId(logDto.getProcessInstanceId())
                .stepName(logDto.getStepName())
                .serviceName(logDto.getServiceName())
                .requestBody(logDto.getRequestBody())
                .responseBody(logDto.getResponseBody())
                .timestamp(logDto.getTimestamp())
                .build();
    }
    private LogDto entityToDto(LogEntity logEntity) {
        return LogDto.builder()
                .activityId(logEntity.getActivityId())
                .processInstanceId(logEntity.getProcessInstanceId())
                .stepName(logEntity.getStepName())
                .serviceName(logEntity.getServiceName())
                .requestBody(logEntity.getRequestBody())
                .responseBody(logEntity.getResponseBody())
                .timestamp(logEntity.getTimestamp())
                .build();
    }
    public LogDto save(LogDto logDto) {
        LogEntity logEntity = dtoToEntity(logDto);
        LogEntity savedLog = logRepository.save(logEntity);
        log.info("LogService - save - Log kaydedildi: {}", savedLog);
        return entityToDto(savedLog);
    }
    public List<LogDto> findByProcessInstanceIdAndActivityId(String processInstanceId, String activityId) {
        List<LogEntity> logEntities = logRepository.findByProcessInstanceIdAndActivityIdOrderByTimestampDesc(processInstanceId, activityId);
        log.info("LogService - findByProcessInstanceIdAndActivityId - Log bulundu: {}", logEntities.size());
        return logEntities.stream().map(this::entityToDto).collect(Collectors.toList());
    }
    public List<LogDto> findAllByProcessInstanceId(String processInstanceId) {
        List<LogEntity> logEntities = logRepository.findByProcessInstanceIdOrderByTimestampDesc(processInstanceId);
        log.info("LogService - findAll - Log bulundu: {}", logEntities.size());
        return logEntities.stream().map(this::entityToDto).collect(Collectors.toList());
    }
}
