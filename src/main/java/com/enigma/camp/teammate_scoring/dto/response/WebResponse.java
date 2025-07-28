package com.enigma.camp.teammate_scoring.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WebResponse<T> {
    private String status;
    private String message;
    private String errorCode;
    private T data;
    private String timeStamp;

    public static <T> WebResponse<T> success(T data){
        return new WebResponse<>("success", null, null, data, LocalDateTime.now().toString());
    }

    public static <T> WebResponse<T> error(String errorCode, String message){
        return new WebResponse<>("error", errorCode, message, null, LocalDateTime.now().toString());
    }

    public static <T> WebResponse<T> error(String errorCode, String message, T errors){
        return new WebResponse<>("error", errorCode, message, errors, LocalDateTime.now().toString());
    }
}
