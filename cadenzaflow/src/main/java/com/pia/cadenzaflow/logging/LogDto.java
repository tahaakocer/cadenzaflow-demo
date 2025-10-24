package com.pia.cadenzaflow.logging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogDto {

    private String activityId;
    private String processInstanceId;
    private String stepName;
    private String serviceName;
    private String requestBody;
    private String responseBody;
    private LocalDateTime timestamp;
}