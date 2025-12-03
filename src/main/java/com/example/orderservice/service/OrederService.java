package com.example.orderservice.service;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.OrderStatusDto;
import com.example.orderservice.entity.enums.OrderStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrederService {

    void createOrder(UUID userId);
    void removeOrder(Long id);
    OrderResponseDto changeOrderStatus(Long id, OrderStatusDto status, UUID userId);
    OrderResponseDto addOrderItem (Long orderId, Long itemId, Integer quantity, UUID userId);
    OrderResponseDto getOrder(Long orderId, UUID userId);
    List<OrderResponseDto> getListOrder(UUID userId);
    Page<OrderResponseDto> getOrdersFromDate(UUID userId, List<OrderStatus> statuses, LocalDate createDateFrom, LocalDate createDateTo, Pageable pageable);

}
