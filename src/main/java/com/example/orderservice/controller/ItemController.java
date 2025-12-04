package com.example.orderservice.controller;

import com.example.orderservice.dto.ItemResponseDto;
import com.example.orderservice.dto.RequestDto;
import com.example.orderservice.service.ItemService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth/item")
public class ItemController {
    private final ItemService itemService;

    @PostMapping("/create-item")
    @ResponseStatus(HttpStatus.CREATED)
    public void createItem (@RequestBody @Valid ItemResponseDto itemDto) {
        itemService.createItem(itemDto);
    }

    @PostMapping("/remove-item")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem (@RequestBody @Valid RequestDto requestDto) {
        itemService.removeItem(requestDto.getItemId());
    }

    @PostMapping("/get-item")
    @ResponseStatus(HttpStatus.OK)
    public ItemResponseDto getItem (@RequestBody @Valid RequestDto requestDto) {
        return itemService.getItem(requestDto.getItemId());
    }

    @GetMapping("/get-all-items")
    @ResponseStatus(HttpStatus.OK)
    public List<ItemResponseDto> getAllItems () {
        return itemService.getAllItems();
    }

    @PostMapping("/update-item")
    @ResponseStatus(HttpStatus.OK)
    public ItemResponseDto updateItem (@RequestBody @Valid ItemResponseDto itemDto) {
        return itemService.updateItem(itemDto);
    }

}
