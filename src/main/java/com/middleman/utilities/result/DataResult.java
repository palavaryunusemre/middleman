package com.middleman.utilities.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.middleman.dto.PageInfoDto.PageInfoResponse;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataResult<T> extends Result {
    private final T data;
    private final PageInfoResponse pageInfo;

    private DataResult(boolean success, int code, String message, List<String> errors,
                       T data, PageInfoResponse pageInfo) {
        super(success, code, message, errors);
        this.data = data;
        this.pageInfo = pageInfo;
    }

    public static <T> DataResult<T> success(T data) {
        return new DataResult<>(true, 200, null, null, data, null);
    }

    public static <T> DataResult<T> success(T data, String message) {
        return new DataResult<>(true, 200, message, null, data, null);
    }

    public static <T> DataResult<T> success(T data, PageInfoResponse pageInfo) {
        return new DataResult<>(true, 200, null, null, data, pageInfo);
    }

    public static <T> DataResult<T> failure(int code, String message) {
        return new DataResult<>(false, code, message, null, null, null);
    }

    public static <T> DataResult<T> failure(int code, String message, List<String> errors) {
        return new DataResult<>(false, code, message, errors, null, null);
    }
}
