package com.example.orderservice.service.impl;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.enums.OrderStatus;
import com.example.orderservice.repositiry.OrderRepository;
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

@Service
@Slf4j
@RequiredArgsConstructor
public class OrederServiceImpl {

    private final OrderRepository orderRepository;

    public Page<Order> getOrdersFromDate(
        UUID userId, // может быть null для админа
        List<OrderStatus> statuses,
        LocalDate createDateFrom,
        LocalDate createDateTo,
        Pageable pageable) {

        Specification<Order> spec = OrderSpecifications.withFilters(
            userId, statuses, createDateFrom, createDateTo);

        return orderRepository.findAll(spec, pageable);
    }

}
