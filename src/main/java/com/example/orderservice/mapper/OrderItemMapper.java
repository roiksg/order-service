package com.example.orderservice.mapper;

import com.example.orderservice.dto.OrderItemResponseDto;
import com.example.orderservice.entity.OrderItem;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    OrderItemResponseDto toDto(OrderItem orderItem);

    OrderItem toEntity(OrderItemResponseDto orderItemResponseDto);

    List<OrderItemResponseDto> toListDto(List<OrderItem> orderItems);

    List<OrderItem> toListEntity(List<OrderItemResponseDto> orderItemResponseDto);

}
