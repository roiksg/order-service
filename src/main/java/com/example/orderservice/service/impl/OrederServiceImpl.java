package com.example.orderservice.service.impl;

import static com.example.orderservice.util.ExceptionMessage.ITEM_NOT_FOUND_BY_ID;
import static com.example.orderservice.util.ExceptionMessage.ORDER_NOT_FOUND_BY_ID;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.OrderStatusDto;
import com.example.orderservice.entity.Item;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.enums.OrderStatus;
import com.example.orderservice.exeption.NotFoundException;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.repositiry.ItemRepository;
import com.example.orderservice.repositiry.OrderItemRepository;
import com.example.orderservice.repositiry.OrderRepository;
import com.example.orderservice.service.OrederService;
import com.example.orderservice.util.Util;
import com.example.orderservice.util.specification.OrderSpecifications;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrederServiceImpl implements OrederService {

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderMapper orderMapper;
    private final Util util;

    @Transactional
    @Override
    public void createOrder(UUID userId) {

        Order order = new Order();
        order.setUserId(userId);
        orderRepository.save(order);
    }

    @Transactional
    @Override
    public void removeOrder(Long id) {

        Order order = orderRepository.findById(id).orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND_BY_ID.getDescription()));
        order.setDeleted(true);
        orderRepository.save(order);
    }

    @Transactional
    @Override
    public OrderResponseDto changeOrderStatus(Long id, OrderStatusDto status, UUID userId) {

        Order order = orderRepository.findById(id).orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND_BY_ID.getDescription()));
        order.setStatus(status.getStatus());
        orderRepository.save(order);

        return util.getDto(userId, order);
    }

    @Transactional
    @Override
    public OrderResponseDto addOrderItem (Long orderId, Long itemId, Integer quantity, UUID userId) {

        Order order = orderRepository.findById(orderId).orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND_BY_ID.getDescription()));
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new NotFoundException(ITEM_NOT_FOUND_BY_ID.getDescription()));
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setItem(item);
        orderItem.setQuantity(quantity);
        List<OrderItem> listOrderItem =  order.getItems();
        listOrderItem.add(orderItem);
        order.setItems(listOrderItem);
        orderItemRepository.save(orderItem);
        order = util.changeTotalPrice(order, listOrderItem);
        orderRepository.save(order);

        return util.getDto(userId, order);
    }

    @Override
    public OrderResponseDto getOrder(Long orderId, UUID userId) {

        Order order = orderRepository.findById(orderId).orElse(null);

        return util.getDto(userId, order);
    }

    @Override
    public  List<OrderResponseDto> getListOrder(UUID userId) {
        List<Order> orders = orderRepository.findAllWhereUser(userId);
        return util.getDtoList(userId, orders);
    }

    @Override
    public Page<OrderResponseDto> getOrdersFromDate(

        UUID userId,
        List<OrderStatus> statuses,
        LocalDate createDateFrom,
        LocalDate createDateTo,
        Pageable pageable) {

        Specification<Order> spec = OrderSpecifications.withFilters(
            userId, statuses, createDateFrom, createDateTo);

        Page<Order> orderPage = orderRepository.findAll(spec, pageable);


        return orderPage.map(orderMapper::toDto);
    }

}
