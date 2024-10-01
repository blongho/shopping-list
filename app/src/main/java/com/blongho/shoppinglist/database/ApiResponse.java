package com.blongho.shoppinglist.database;

public interface ApiResponse {
    void onSuccess(Object responseData);

    void onError(Object error);
}
