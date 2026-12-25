package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class ErrorResponse {

    private final ErrorBody error;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class ErrorBody {
        private final String code;
        private final String message;
        private final List<ErrorDetail> details;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class ErrorDetail {
        private final String field;
        private final String issue;
    }

    public static ErrorResponse of(String code, String message) {
        return ErrorResponse.builder()
                .error(ErrorBody.builder()
                        .code(code)
                        .message(message)
                        .details(List.of())
                        .build())
                .build();
    }

    public static ErrorResponse of(String code, String message, List<ErrorDetail> details) {
        return ErrorResponse.builder()
                .error(ErrorBody.builder()
                        .code(code)
                        .message(message)
                        .details(details)
                        .build())
                .build();
    }
}
