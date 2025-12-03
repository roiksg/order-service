package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.service.OrderItemService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth/order-item")
public class OrderItemController {

    private final OrderItemService orderItemService;

    @PostMapping("/change-order-item")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDto changeOrderItem(@RequestBody Long orderItemId, @RequestBody int quantity, @RequestBody UUID userId) {
        return orderItemService.changeOrderItem(orderItemId, quantity, userId);
    }

    @PostMapping("/remove-order-item")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeOrderItem(@RequestBody Long orderItemId) {
        orderItemService.removeOrderItem(orderItemId);
    }

}
