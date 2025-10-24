package com.pia.cadenzaflow.delegate;

import com.google.gson.Gson;
import com.pia.cadenzaflow.logging.LogDto;
import com.pia.cadenzaflow.exception.*;
import com.pia.cadenzaflow.logging.LogService;
import com.pia.cadenzaflow.utils.Utils;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.Expression;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class GenericServiceDelegate implements JavaDelegate {
    private final WebClient webClient;
    private final Gson gson;
    private final LogService logService;
    private Expression serviceName;
    private Expression parameters;
    private Expression results;

    private String serviceUrl;
    private Map<String, Object> requestBody;
    private Map fullResponse;
    private List<String> parameterKeys;
    private List<String> resultFields;


    public GenericServiceDelegate(WebClient webClient, Gson gson, LogService logService) {
        this.webClient = webClient;
        this.gson = gson;
        this.logService = logService;
    }

    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        initializeVariables(delegateExecution);

        buildRequestBody(delegateExecution);

        callDownstreamService(delegateExecution);

        processResponse(delegateExecution);

        logExecution(delegateExecution);
    }
    private void initializeVariables(DelegateExecution execution) {
        String parametersVal;
        String resultsVal;
        try {
            serviceUrl = (String) serviceName.getValue(execution);
            parametersVal = (String) parameters.getValue(execution);
            resultsVal = (String) results.getValue(execution);
        } catch (Exception e) {
            log.error("GenericServiceDelegate - Hata oluştu: {}", e.getMessage(), e);
            execution.setVariable("errorMessage", e.getMessage());
            throw new BpmnError("SERVICE_ERROR", e.getMessage());
        }
        log.info("GenericServiceDelegate - serviceUrl: {}", serviceUrl);
        log.info("GenericServiceDelegate - parameters: {}", parametersVal);
        log.info("GenericServiceDelegate - results: {}", resultsVal);

        parameterKeys = Utils.StringSplit(parametersVal);
        resultFields = Utils.StringSplit(resultsVal);

        requestBody = new HashMap<>();
        fullResponse = new HashMap<>();
    }
    private void buildRequestBody(DelegateExecution execution) {
        try {
            for (String key : parameterKeys) {
                key = key.trim();
                Object value = getParameterValue(execution, key);

                if (value != null) {
                    String requestKey = key;
                    if (key.contains("Results")) {
                        String[] parts = key.split("\\.");
                        requestKey = parts[parts.length - 1];
                    }
                    requestBody.put(requestKey, value);
                    log.info("Request body param '{}' = {}", requestKey, value);
                } else {
                    String msg = "Parametre '" + key + "' process variable'larda veya Results map'lerinde bulunamadı.";
                    log.warn(msg);
                    throw new ParameterResolutionException(msg);
                }
            }

            log.info("GenericServiceDelegate - Oluşturulan Request Body: {}", requestBody);

        } catch (Exception e) {
            log.error("GenericServiceDelegate - buildRequestBody hata: {}", e.getMessage(), e);
            execution.setVariable("errorMessage", e.getMessage());
            // Camunda sürecine hata fırlatıyoruz ki BPMN boundary error yakalasın:
            throw new BpmnError("SERVICE_ERROR", e.getMessage());
        }
    }

    private Object getParameterValue(DelegateExecution execution, String param) {

        Object value = execution.getVariable(param);
        if (value != null) {
            log.info("Parametre '{}' process variables'dan bulundu: {}", param, value);
            return value;
        }

        @SuppressWarnings("unchecked")
        List<String> resultKeys = (List<String>) execution.getVariable("resultKeys");
        if (resultKeys == null || resultKeys.isEmpty()) {
            log.warn("Hiçbir Results variable'ı bulunamadı.");
            return null;
        }

        if (param.contains("Results")) {
            String[] parts = param.split("\\."); ///ST_DemoService_Results.data.firstName gibi
            String resultKey = parts[0]; /// ST_DemoService_Results gibi gibi
            if (execution.hasVariable(resultKey)) {
                @SuppressWarnings("unchecked")
                Map<String, Object> resultMap = (Map<String, Object>) execution.getVariable(resultKey);
                if (resultMap != null) {
                    Object result = extractNestedValue(resultMap, parts, 1);
                    if (result != null) {
                        log.info("Parametre '{}' Results '{}' içinden bulundu: {}", param, resultKey, result);
                        return result;
                    }
                }
            }
            log.warn("Results '{}' bulunamadı veya değer yok.", resultKey);
            return null;
        }

        for (int i = resultKeys.size() - 1; i >= 0; i--) {
            String key = resultKeys.get(i);
            @SuppressWarnings("unchecked")
            Map<String, Object> resultMap = (Map<String, Object>) execution.getVariable(key);
            if (resultMap != null && resultMap.containsKey(param)) {
                log.info("Parametre '{}' Results '{}' içinden bulundu: {}", param, key, resultMap.get(param));
                return resultMap.get(param);
            }
        }

        for (int i = resultKeys.size() - 1; i >= 0; i--) {
            String key = resultKeys.get(i);
            @SuppressWarnings("unchecked")
            Map<String, Object> resultMap = (Map<String, Object>) execution.getVariable(key);
            if (resultMap != null) {
                Object result = searchInMap(resultMap, param);
                if (result != null) {
                    log.info("Parametre '{}' Results '{}' içinde derinlemesine bulundu: {}", param, key, result);
                    return result;
                }
            }
        }

        log.warn("Parametre '{}' hiçbir yerde bulunamadı.", param);
        return null;
    }
    private Object extractNestedValue(Map<String, Object> map, String[] parts, int index) {
        if (index >= parts.length) {
            return null;
        }
        Object value = map.get(parts[index]);
        if (value == null) {
            return null;
        }
        if (index == parts.length - 1) {
            return value;
        }
        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> nestedMap = (Map<String, Object>) value;
            return extractNestedValue(nestedMap, parts, index + 1);
        }
        return null;
    }
    private Object searchInMap(Map<String, Object> map, String param) {
        if (map.containsKey(param)) {
            return map.get(param);
        }
        for (Object value : map.values()) {
            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> nestedMap = (Map<String, Object>) value;
                Object result = searchInMap(nestedMap, param);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
    @SuppressWarnings("unchecked")
    private void callDownstreamService(DelegateExecution execution) {
        try {
            Map<String, Object> responseMap =
                    webClient
                            .post()
                            .uri(serviceUrl)
                            .bodyValue(requestBody)
                            .retrieve()
                            .onStatus(
                                    HttpStatusCode::is4xxClientError,
                                    clientResponse -> clientResponse
                                            .bodyToMono(String.class)
                                            .flatMap(errBody -> Mono.error(
                                                    new DownstreamClientException(
                                                            clientResponse.statusCode().value(),
                                                            errBody
                                                    )
                                            ))
                            )
                            .onStatus(
                                    HttpStatusCode::is5xxServerError,
                                    clientResponse -> clientResponse
                                            .bodyToMono(String.class)
                                            .flatMap(errBody -> Mono.error(
                                                    new DownstreamServerException(
                                                            clientResponse.statusCode().value(),
                                                            errBody
                                                    )
                                            ))
                            )
                            .bodyToMono(Map.class)
                            .block();

            if (responseMap == null) {
                String errorMsg = "Mikroservisten boş response alındı.";
                log.error(errorMsg);
                this.fullResponse = new HashMap<>();
                this.fullResponse.put("errorMessage", errorMsg);
                execution.setVariable("errorMessage", errorMsg);

                throw new InvalidDownstreamResponseException(errorMsg);
            }
            this.fullResponse = responseMap;
            log.info("GenericServiceDelegate - Full Response: {}", fullResponse);

        } catch (DownstreamClientException | DownstreamServerException ex) {
            String msg = ex.getMessage();
            log.error(msg, ex);

            execution.setVariable("errorMessage", msg);
            this.fullResponse.put("errorMessage", msg);

            throw new BpmnError("SERVICE_ERROR", msg);

        } catch (InvalidDownstreamResponseException ex) {
            log.error(ex.getMessage(), ex);

            execution.setVariable("errorMessage", ex.getMessage());
            this.fullResponse.put("errorMessage", ex.getMessage());

            throw new BpmnError("SERVICE_ERROR", ex.getMessage());

        } catch (Exception ex) {
            String msg = "Unexpected error calling " + serviceUrl + ": " + ex.getMessage();
            log.error(msg, ex);

            execution.setVariable("errorMessage", msg);
            this.fullResponse.put("errorMessage", msg);

            throw new BpmnError("SERVICE_ERROR", msg);
        }
    }
    private void processResponse(DelegateExecution execution) {

        if (fullResponse.containsKey("code")) {
            int code;
            try {
                code = Integer.parseInt(fullResponse.get("code").toString());
            } catch (NumberFormatException nfe) {
                String errorMsg = "Response 'code' değeri sayı değil: " + fullResponse.get("code");
                log.error(errorMsg);
                execution.setVariable("errorMessage", errorMsg);
                throw new BpmnError("SERVICE_ERROR", errorMsg);
            }

            HttpStatus status = HttpStatus.resolve(code);
            if (status == null || status.isError()) {
                String message = fullResponse.containsKey("message")
                        ? String.valueOf(fullResponse.get("message"))
                        : "Hata oluştu.";
                String errorMsg = "Mikroservis hata kodu: " + code + ", Mesaj: " + message;
                log.error(errorMsg);
                execution.setVariable("errorMessage", errorMsg);
                throw new BpmnError("SERVICE_ERROR", errorMsg);
            }
        }

        Map<String, Object> resultMap = new HashMap<>();
        for (String field : resultFields) {
            field = field.trim();
            if (fullResponse.containsKey(field)) {
                resultMap.put(field, fullResponse.get(field));
                log.info("Result field '{}' = {}", field, fullResponse.get(field));
            } else {
                log.warn("Response içerisinde '{}' alanı bulunamadı.", field);
            }
        }

        String currentResultKey = execution.getCurrentActivityId() + "_Results";
        execution.setVariable(currentResultKey, resultMap);
        log.info("GenericServiceDelegate - Result map '{}' anahtarıyla set edildi.", currentResultKey);

        // 4. Tüm result key'leri bir listede tut (ileride parametre çekmek için)
        @SuppressWarnings("unchecked")
        List<String> resultKeys = (List<String>) execution.getVariable("resultKeys");
        if (resultKeys == null) {
            resultKeys = new ArrayList<>();
        }
        resultKeys.add(currentResultKey);
        execution.setVariable("resultKeys", resultKeys);
    }
    private void logExecution(DelegateExecution execution) {
        try {
            LogDto logDto = LogDto.builder()
                    .activityId(execution.getCurrentActivityId())
                    .processInstanceId(execution.getProcessInstanceId())
                    .stepName(execution.getCurrentActivityName())
                    .serviceName(serviceUrl)
                    .requestBody(gson.toJson(requestBody))
                    .responseBody(fullResponse != null ? gson.toJson(fullResponse) : null)
                    .timestamp(LocalDateTime.now())
                    .build();

            this.logService.save(logDto);
        } catch (Exception e) {
            log.error("Log kaydederken hata oluştu: {}", e.getMessage(), e);
        }
    }
}

