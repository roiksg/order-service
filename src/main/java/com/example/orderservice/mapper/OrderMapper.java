package com.example.orderservice.mapper;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.entity.Order;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponseDto toDto(Order order);

    Order toEntity(OrderResponseDto orderResponseDto);

    List<OrderResponseDto> toListDto(List<Order> orders);

    List<Order> toListEntity(List<OrderResponseDto> orderResponseDto);

}
