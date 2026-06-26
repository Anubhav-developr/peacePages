package com.peacepages.app.data.repository;

public interface RepositoryCallback<T> {
    void onComplete(T value);

    void onError(Throwable throwable);
}
