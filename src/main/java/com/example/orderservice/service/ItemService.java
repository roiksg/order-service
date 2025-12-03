package com.example.orderservice.service;

import com.example.orderservice.dto.ItemResponseDto;
import java.util.List;

public interface ItemService {

    void createItem (ItemResponseDto itemDto);
    void removeItem (Long id);
    ItemResponseDto getItem (Long id);
    List<ItemResponseDto> getAllItems();
    ItemResponseDto updateItem (ItemResponseDto itemDto);


}
