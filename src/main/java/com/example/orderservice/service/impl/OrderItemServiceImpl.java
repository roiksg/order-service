package com.example.orderservice.service.impl;

import static com.example.orderservice.util.ExceptionMessage.ORDER_ITEM_NOT_FOUND_BY_ID;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exeption.NotFoundException;
import com.example.orderservice.repositiry.OrderItemRepository;
import com.example.orderservice.repositiry.OrderRepository;
import com.example.orderservice.service.OrderItemService;
import com.example.orderservice.util.Util;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final Util util;

    @Transactional
    @Override
    public OrderResponseDto changeOrderItem(Long id, int quantity, UUID userId) {
        OrderItem orderItem = orderItemRepository.findById(id).orElseThrow(() -> new NotFoundException(ORDER_ITEM_NOT_FOUND_BY_ID.getDescription()));
        orderItem.setQuantity(quantity);
        orderItemRepository.save(orderItem);
        Order order = orderItem.getOrder();
        order = util.changeTotalPrice(order);
        orderRepository.save(order);
        return util.getDto(userId, order);
    }

    @Transactional
    @Override
    public void removeOrderItem(Long id) {
        OrderItem orderItem = orderItemRepository.findById(id).orElseThrow(() -> new NotFoundException(ORDER_ITEM_NOT_FOUND_BY_ID.getDescription()));
        Order order = orderItem.getOrder();
        List<OrderItem> list = order.getItems();
        list.remove(orderItem);
        order.setItems(list);
        order = util.changeTotalPrice(order);
        orderItemRepository.delete(orderItem);
        orderRepository.save(order);
    }

}
