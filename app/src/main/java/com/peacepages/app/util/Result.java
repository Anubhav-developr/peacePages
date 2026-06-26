package com.peacepages.app.util;

public class Result<T> {
    public final T data;
    public final Throwable error;
    public final boolean loading;

    private Result(T data, Throwable error, boolean loading) {
        this.data = data;
        this.error = error;
        this.loading = loading;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(data, null, false);
    }

    public static <T> Result<T> error(Throwable error) {
        return new Result<>(null, error, false);
    }

    public static <T> Result<T> loading() {
        return new Result<>(null, null, true);
    }

    public boolean isSuccess() {
        return !loading && error == null;
    }
}
