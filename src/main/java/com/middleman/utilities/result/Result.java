package com.middleman.utilities.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result {
    private final boolean success;
    private final int code;
    private final String message;
    private final List<String> errors;

    protected Result(boolean success, int code, String message, List<String> errors) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.errors = errors;
    }

    public static Result ok() {
        return new Result(true, 200, null, null);
    }

    public static Result ok(String message) {
        return new Result(true, 200, message, null);
    }

    public static Result error(int code, String message) {
        return new Result(false, code, message, null);
    }

    public static Result error(int code, String message, List<String> errors) {
        return new Result(false, code, message, errors);
    }
}
