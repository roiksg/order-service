package com.example.orderservice.service.impl;

import static com.example.orderservice.util.ExceptionMessage.ITEM_NOT_FOUND_BY_ID;

import com.example.orderservice.dto.ItemResponseDto;
import com.example.orderservice.entity.Item;
import com.example.orderservice.exeption.NotFoundException;
import com.example.orderservice.mapper.ItemMapper;
import com.example.orderservice.repositiry.ItemRepository;
import com.example.orderservice.service.ItemService;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    @Transactional
    @Override
    public void createItem (ItemResponseDto itemDto) {
        Item item = itemMapper.toEntity(itemDto);
        itemRepository.save(item);
    }

    @Transactional
    @Override
    public void removeItem (Long id) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new NotFoundException(ITEM_NOT_FOUND_BY_ID.getDescription()));
        itemRepository.delete(item);
    }

    @Override
    public ItemResponseDto getItem (Long id) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new NotFoundException(ITEM_NOT_FOUND_BY_ID.getDescription()));
        return itemMapper.toDto(item);
    }

    @Override
    @Transactional
    public ItemResponseDto updateItem (ItemResponseDto itemDto) {
        Item item = itemRepository.findById(itemDto.getId()).orElseThrow(() -> new NotFoundException(ITEM_NOT_FOUND_BY_ID.getDescription()));
        item.setName(itemDto.getName());
        item.setPrice(itemDto.getPrice());
        itemRepository.save(item);
        return itemDto;
    }

    @Override
    public List<ItemResponseDto> getAllItems() {
        List<Item> items = itemRepository.findAll();
        return itemMapper.toDto(items);
    }

}
