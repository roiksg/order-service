package com.example.orderservice.service;

import com.example.orderservice.dto.ItemResponseDto;
import com.example.orderservice.entity.Item;
import com.example.orderservice.exeption.NotFoundException;
import com.example.orderservice.mapper.ItemMapper;
import com.example.orderservice.repositiry.ItemRepository;
import com.example.orderservice.service.impl.ItemServiceImpl;
import com.example.orderservice.util.ExceptionMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты сервиса ItemServiceImpl")
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    private Item item;
    private ItemResponseDto itemDto;
    private List<Item> items;
    private List<ItemResponseDto> itemDtos;

    @BeforeEach
    void setUp() {
        item = Item.builder()
            .id(1L)
            .name("Test Item")
            .price(new BigDecimal("100.00"))
            .build();

        itemDto = ItemResponseDto.builder()
            .id(1L)
            .name("Test Item")
            .price(new BigDecimal("100.00"))
            .build();

        items = List.of(
            Item.builder().id(1L).name("Item 1").price(new BigDecimal("100.00")).build(),
            Item.builder().id(2L).name("Item 2").price(new BigDecimal("200.00")).build()
        );

        itemDtos = List.of(
            ItemResponseDto.builder().id(1L).name("Item 1").price(new BigDecimal("100.00")).build(),
            ItemResponseDto.builder().id(2L).name("Item 2").price(new BigDecimal("200.00")).build()
        );
    }

    @Test
    @DisplayName("Создание нового элемента - успешный сценарий")
    void createItem_Success() {
        // Arrange
        when(itemMapper.toEntity(itemDto)).thenReturn(item);

        // Act
        itemService.createItem(itemDto);

        // Assert
        verify(itemMapper).toEntity(itemDto);
        verify(itemRepository).save(item);
        verifyNoMoreInteractions(itemMapper, itemRepository);
    }

    @Test
    @DisplayName("Удаление элемента - успешный сценарий")
    void removeItem_Success() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        // Act
        itemService.removeItem(1L);

        // Assert
        verify(itemRepository).findById(1L);
        verify(itemRepository).delete(item);
        verifyNoMoreInteractions(itemRepository);
    }

    @Test
    @DisplayName("Удаление элемента - элемент не найден")
    void removeItem_NotFound() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> itemService.removeItem(1L));

        assertEquals(ExceptionMessage.ITEM_NOT_FOUND_BY_ID.getDescription(), exception.getMessage());
        verify(itemRepository).findById(1L);
        verify(itemRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Получение элемента - успешный сценарий")
    void getItem_Success() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemMapper.toDto(item)).thenReturn(itemDto);

        // Act
        ItemResponseDto result = itemService.getItem(1L);

        // Assert
        assertNotNull(result);
        assertEquals(itemDto.getId(), result.getId());
        assertEquals(itemDto.getName(), result.getName());
        assertEquals(itemDto.getPrice(), result.getPrice());

        verify(itemRepository).findById(1L);
        verify(itemMapper).toDto(item);
        verifyNoMoreInteractions(itemRepository, itemMapper);
    }

    @Test
    @DisplayName("Получение элемента - элемент не найден")
    void getItem_NotFound() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> itemService.getItem(1L));

        assertEquals(ExceptionMessage.ITEM_NOT_FOUND_BY_ID.getDescription(), exception.getMessage());
        verify(itemRepository).findById(1L);
        verifyNoInteractions(itemMapper);
    }

    @Test
    @DisplayName("Обновление элемента - успешный сценарий")
    void updateItem_Success() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        // Act
        ItemResponseDto result = itemService.updateItem(itemDto);

        // Assert
        assertNotNull(result);
        assertEquals(itemDto.getId(), result.getId());
        assertEquals(itemDto.getName(), item.getName());
        assertEquals(itemDto.getPrice(), item.getPrice());

        verify(itemRepository).findById(1L);
        verify(itemRepository).save(item);
        verifyNoMoreInteractions(itemRepository);
    }

    @Test
    @DisplayName("Обновление элемента - элемент не найден")
    void updateItem_NotFound() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> itemService.updateItem(itemDto));

        assertEquals(ExceptionMessage.ITEM_NOT_FOUND_BY_ID.getDescription(), exception.getMessage());
        verify(itemRepository).findById(1L);
        verify(itemRepository, never()).save(any());
    }

    @Test
    @DisplayName("Обновление элемента - null DTO")
    void updateItem_NullDto() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> itemService.updateItem(null));
        verifyNoInteractions(itemRepository, itemMapper);
    }

    @Test
    @DisplayName("Получение всех элементов - успешный сценарий с данными")
    void getAllItems_WithData() {
        // Arrange
        when(itemRepository.findAll()).thenReturn(items);
        when(itemMapper.toDto(items)).thenReturn(itemDtos);

        // Act
        List<ItemResponseDto> result = itemService.getAllItems();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(itemDtos, result);

        verify(itemRepository).findAll();
        verify(itemMapper).toDto(items);
        verifyNoMoreInteractions(itemRepository, itemMapper);
    }

    @Test
    @DisplayName("Получение всех элементов - пустой список")
    void getAllItems_EmptyList() {
        // Arrange
        List<Item> emptyItems = List.of();
        List<ItemResponseDto> emptyDtos = List.of();

        when(itemRepository.findAll()).thenReturn(emptyItems);
        when(itemMapper.toDto(emptyItems)).thenReturn(emptyDtos);

        // Act
        List<ItemResponseDto> result = itemService.getAllItems();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(itemRepository).findAll();
        verify(itemMapper).toDto(emptyItems);
        verifyNoMoreInteractions(itemRepository, itemMapper);
    }

    @Test
    @DisplayName("Тестирование маппинга при создании элемента")
    void createItem_MappingTest() {
        // Arrange
        Item mappedItem = Item.builder()
            .id(null)
            .name("Mapped Item")
            .price(new BigDecimal("150.00"))
            .build();

        ItemResponseDto mappingDto = ItemResponseDto.builder()
            .id(null)
            .name("Mapped Item")
            .price(new BigDecimal("150.00"))
            .build();

        when(itemMapper.toEntity(mappingDto)).thenReturn(mappedItem);

        // Act
        itemService.createItem(mappingDto);

        // Assert
        verify(itemMapper).toEntity(mappingDto);
        verify(itemRepository).save(mappedItem);
        verifyNoMoreInteractions(itemMapper, itemRepository);
    }

    @Test
    @DisplayName("Тестирование маппинга при получении всех элементов")
    void getAllItems_MappingTest() {
        // Arrange
        when(itemRepository.findAll()).thenReturn(items);
        when(itemMapper.toDto(items)).thenReturn(itemDtos);

        // Act
        List<ItemResponseDto> result = itemService.getAllItems();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        // Проверяем, что маппер вызван с правильными аргументами
        verify(itemMapper).toDto(eq(items));
        verify(itemRepository).findAll();
    }

    @Test
    @DisplayName("Удаление несуществующего элемента с валидным ID")
    void removeItem_ValidIdNotFound() {
        // Arrange
        Long validId = 999L;
        when(itemRepository.findById(validId)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> itemService.removeItem(validId));

        assertEquals(ExceptionMessage.ITEM_NOT_FOUND_BY_ID.getDescription(), exception.getMessage());
        verify(itemRepository).findById(validId);
    }

    @Test
    @DisplayName("Обновление элемента с нулевым ID")
    void updateItem_ZeroId() {
        // Arrange
        ItemResponseDto zeroIdDto = ItemResponseDto.builder()
            .id(0L)
            .name("Zero ID Item")
            .price(new BigDecimal("50.00"))
            .build();

        when(itemRepository.findById(0L)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> itemService.updateItem(zeroIdDto));

        assertEquals(ExceptionMessage.ITEM_NOT_FOUND_BY_ID.getDescription(), exception.getMessage());
        verify(itemRepository).findById(0L);
    }
}
