package com.alex.shopping.service;

import com.alex.shopping.response.Result;

public interface OrderService {
    Result createOrder(String productId, int num);

    Result getBuyerOrder(int page, int size);

    Result cancelOrder(String orderId);

    Result getBusinessOrder(int page, int size);

    Result transport(String transportNum, String orderId);

    Result getBuyerIndex();

    Result getAddress(String orderId);

    Result finishedOrder(String orderId);
}
