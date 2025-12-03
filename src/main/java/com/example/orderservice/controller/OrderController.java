package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.OrderStatusDto;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth/order")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create-order")
    @ResponseStatus(HttpStatus.CREATED)
    public void createOrder(@RequestBody UUID userId) {
        orderService.createOrder(userId);
    }

    @PostMapping("/remove-order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeOrder(@RequestBody Long orderId) {
        orderService.removeOrder(orderId);
    }

    @PostMapping("/change-order-status")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDto changeOrderStatus(@RequestBody Long orderId, @RequestBody @Valid OrderStatusDto status, @RequestBody UUID userId) {
        return orderService.changeOrderStatus(orderId, status, userId);
    }

    @PostMapping("/add-order-item")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDto addOrderItem (@RequestBody Long orderId, @RequestBody Long itemId, @RequestBody Integer quantity, @RequestBody UUID userId) {
        return orderService.addOrderItem(orderId, itemId, quantity, userId);
    }

    @PostMapping("/get-order")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDto getOrder(@RequestBody Long orderId, @RequestBody UUID userId) {
        return orderService.getOrder(orderId, userId);
    }

    @PostMapping("/get-list-order")
    @ResponseStatus(HttpStatus.OK)
    public List<OrderResponseDto> getListOrder(@RequestBody UUID userId) {
        return orderService.getListOrder(userId);
    }

    @PostMapping("/get-orders-from-date")
    @ResponseStatus(HttpStatus.OK)
    public Page<OrderResponseDto> getOrdersFromDate(
        @RequestBody UUID userId,
        @RequestBody LocalDate createDateFrom,
        @RequestBody LocalDate createDateTo,
        @PageableDefault(size = 20, sort = "createDate") Pageable pageable) {

        return orderService.getOrdersFromDate(userId, createDateFrom, createDateTo, pageable);

    }

}
