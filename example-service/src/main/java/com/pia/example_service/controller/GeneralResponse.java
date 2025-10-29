package com.pia.example_service.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class GeneralResponse<T> {
    private String code;
    private String message;
    private T data;
}
