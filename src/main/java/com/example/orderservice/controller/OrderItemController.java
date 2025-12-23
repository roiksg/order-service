package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.RequestDto;
import com.example.orderservice.service.OrderItemService;
import jakarta.validation.Valid;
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
    public OrderResponseDto changeOrderItem(@RequestBody @Valid RequestDto requestDto) {
        return orderItemService.changeOrderItem(requestDto.getOrderItemId(),
            requestDto.getQuantity(), requestDto.getUserId());
    }

    @PostMapping("/remove-order-item")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeOrderItem(@RequestBody @Valid RequestDto requestDto) {
        orderItemService.removeOrderItem(requestDto.getOrderItemId());
    }

}
