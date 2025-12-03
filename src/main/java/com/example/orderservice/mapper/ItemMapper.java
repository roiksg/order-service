package com.example.orderservice.mapper;

import com.example.orderservice.dto.ItemResponseDto;
import com.example.orderservice.entity.Item;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ItemMapper {

    ItemResponseDto toDto(Item item);

    Item toEntity(ItemResponseDto item);

    List<ItemResponseDto> toDto(List<Item> items);

    List<Item> toEntity(List<ItemResponseDto> items);
}
