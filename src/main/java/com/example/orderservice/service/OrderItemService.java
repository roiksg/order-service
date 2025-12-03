package com.example.orderservice.service;

import com.example.orderservice.dto.OrderResponseDto;
import java.util.UUID;

public interface OrderItemService {

    OrderResponseDto changeOrderItem(Long id, int quantity, UUID userId);
    void removeOrderItem(Long id);

}
