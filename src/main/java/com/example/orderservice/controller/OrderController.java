package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.OrderStatusDto;
import com.example.orderservice.dto.RequestDto;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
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
    public void createOrder(@RequestBody @Valid RequestDto requestDto) {
        orderService.createOrder(requestDto.getUserId());
    }

    @PostMapping("/remove-order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeOrder(@RequestBody Long orderId) {
        orderService.removeOrder(orderId);
    }

    @PostMapping("/change-order-status")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDto changeOrderStatus(@RequestBody @Valid RequestDto requestDto, @RequestBody @Valid OrderStatusDto status) {
        return orderService.changeOrderStatus(requestDto.getOrderId(), status, requestDto.getUserId());
    }

    @PostMapping("/add-order-item")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDto addOrderItem (@RequestBody @Valid RequestDto requestDto) {
        return orderService.addOrderItem(requestDto.getOrderId(), requestDto.getItemId(),
            requestDto.getQuantity(), requestDto.getUserId());
    }

    @PostMapping("/get-order")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDto getOrder(@RequestBody @Valid RequestDto requestDto) {
        return orderService.getOrder(requestDto.getOrderId(), requestDto.getUserId());
    }

    @PostMapping("/get-list-order")
    @ResponseStatus(HttpStatus.OK)
    public List<OrderResponseDto> getListOrder(@RequestBody @Valid RequestDto requestDto) {
        return orderService.getListOrder(requestDto.getUserId());
    }

    @PostMapping("/get-orders-from-date")
    @ResponseStatus(HttpStatus.OK)
    public Page<OrderResponseDto> getOrdersFromDate(
        @RequestBody @Valid RequestDto requestDto,
        @PageableDefault(size = 20, sort = "createDate") Pageable pageable) {

        return orderService.getOrdersFromDate(requestDto.getUserId(), requestDto.getCreateDateFrom(), requestDto.getCreateDateTo(), pageable);
    }
}
