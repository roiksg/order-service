package com.example.orderservice.service;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.UserInfoDto;
import com.example.orderservice.entity.Item;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.enums.OrderStatus;
import com.example.orderservice.entity.enums.UserType;
import com.example.orderservice.exeption.NotFoundException;
import com.example.orderservice.repositiry.OrderItemRepository;
import com.example.orderservice.repositiry.OrderRepository;
import com.example.orderservice.service.impl.OrderItemServiceImpl;
import com.example.orderservice.util.ExceptionMessage;
import com.example.orderservice.util.Util;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты сервиса OrderItemServiceImpl")
class OrderItemServiceImplTest {

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private Util util;

    @InjectMocks
    private OrderItemServiceImpl orderItemService;

    private OrderItem orderItem;
    private Order order;
    private Item item;
    private OrderResponseDto orderResponseDto;
    private UserInfoDto userInfoDto;
    private UUID userId;
    private List<OrderItem> orderItems;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        item = Item.builder()
            .id(1L)
            .name("Test Item")
            .price(new BigDecimal("100.00"))
            .build();

        orderItem = OrderItem.builder()
            .id(1L)
            .item(item)
            .quantity(2)
            .build();

        orderItems = new ArrayList<>();
        orderItems.add(orderItem);

        order = Order.builder()
            .id(1L)
            .items(orderItems)
            .status(OrderStatus.CREATED)
            .totalPrice(new BigDecimal("200.00"))
            .createDate(LocalDate.now())
            .build();

        orderItem.setOrder(order);

        userInfoDto = UserInfoDto.builder()
            .id(userId)
            .name("John")
            .surname("Doe")
            .email("john.doe@example.com")
            .birthDate(LocalDate.of(1990, 1, 1))
            .active(UserType.ACTIVE)
            .build();

        orderResponseDto = OrderResponseDto.builder()
            .id(1L)
            .user(userInfoDto)
            .status(OrderStatus.CREATED)
            .totalPrice(new BigDecimal("200.00"))
            .createDate(LocalDate.now())
            .items(new ArrayList<>())
            .build();
    }

    @Test
    @DisplayName("Изменение количества элемента заказа - успешный сценарий")
    void changeOrderItem_Success() {
        // Arrange
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(orderItem));
        when(util.changeTotalPrice(order)).thenReturn(order);
        when(orderRepository.save(order)).thenReturn(order);
        when(util.getDto(userId, order)).thenReturn(orderResponseDto);

        // Act
        OrderResponseDto result = orderItemService.changeOrderItem(1L, 3, userId);

        // Assert
        assertNotNull(result);
        assertEquals(orderResponseDto, result);
        assertEquals(3, orderItem.getQuantity());
        verify(orderItemRepository).findById(1L);
        verify(orderItemRepository).save(orderItem);
        verify(util).changeTotalPrice(order);
        verify(orderRepository).save(order);
        verify(util).getDto(userId, order);
        verifyNoMoreInteractions(orderItemRepository, orderRepository, util);
    }

    @Test
    @DisplayName("Изменение количества элемента заказа - элемент не найден")
    void changeOrderItem_NotFound() {
        // Arrange
        when(orderItemRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> orderItemService.changeOrderItem(1L, 3, userId));
        assertEquals(ExceptionMessage.ORDER_ITEM_NOT_FOUND_BY_ID.getDescription(), exception.getMessage());
        verify(orderItemRepository).findById(1L);
        verifyNoInteractions(orderRepository, util);
        verify(orderItemRepository, never()).save(any());
    }

    @Test
    @DisplayName("Изменение количества элемента заказа - отрицательное количество")
    void changeOrderItem_NegativeQuantity() {
        // Arrange
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(orderItem));
        when(util.changeTotalPrice(order)).thenReturn(order);
        when(orderRepository.save(order)).thenReturn(order);
        when(util.getDto(userId, order)).thenReturn(orderResponseDto);

        // Act
        OrderResponseDto result = orderItemService.changeOrderItem(1L, -1, userId);

        // Assert
        assertNotNull(result);
        assertEquals(-1, orderItem.getQuantity());
        verify(orderItemRepository).findById(1L);
        verify(orderItemRepository).save(orderItem);
        verify(util).changeTotalPrice(order);
        verify(orderRepository).save(order);
        verify(util).getDto(userId, order);
    }

    @Test
    @DisplayName("Изменение количества элемента заказа - null userId")
    void changeOrderItem_NullUserId() {
        // Arrange
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(orderItem));
        when(util.changeTotalPrice(order)).thenReturn(order);
        when(orderRepository.save(order)).thenReturn(order);
        when(util.getDto(null, order)).thenReturn(orderResponseDto);

        // Act
        OrderResponseDto result = orderItemService.changeOrderItem(1L, 3, null);

        // Assert
        assertNotNull(result);
        assertEquals(orderResponseDto, result);
        verify(orderItemRepository).findById(1L);
        verify(orderItemRepository).save(orderItem);
        verify(util).changeTotalPrice(order);
        verify(orderRepository).save(order);
        verify(util).getDto(null, order);
    }

    @Test
    @DisplayName("Удаление элемента заказа - успешный сценарий")
    void removeOrderItem_Success() {
        // Arrange
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(orderItem));
        when(util.changeTotalPrice(order)).thenReturn(order);
        when(orderRepository.save(order)).thenReturn(order);

        // Act
        orderItemService.removeOrderItem(1L);

        // Assert
        assertEquals(0, order.getItems().size());
        verify(orderItemRepository).findById(1L);
        verify(orderItemRepository).delete(orderItem);
        verify(util).changeTotalPrice(order);
        verify(orderRepository).save(order);
        verifyNoMoreInteractions(orderItemRepository, orderRepository, util);
    }

    @Test
    @DisplayName("Удаление элемента заказа - элемент не найден")
    void removeOrderItem_NotFound() {
        // Arrange
        when(orderItemRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> orderItemService.removeOrderItem(1L));
        assertEquals(ExceptionMessage.ORDER_ITEM_NOT_FOUND_BY_ID.getDescription(), exception.getMessage());
        verify(orderItemRepository).findById(1L);
        verify(orderItemRepository, never()).delete(any());
        verifyNoInteractions(orderRepository, util);
    }

    @Test
    @DisplayName("Удаление элемента заказа - пустой список элементов после удаления")
    void removeOrderItem_EmptyItemsList() {
        // Arrange
        OrderItem anotherOrderItem = OrderItem.builder()
            .id(2L)
            .item(item)
            .quantity(1)
            .order(order)
            .build();
        order.getItems().add(anotherOrderItem);
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(orderItem));
        when(util.changeTotalPrice(order)).thenReturn(order);
        when(orderRepository.save(order)).thenReturn(order);

        // Act
        orderItemService.removeOrderItem(1L);

        // Assert
        assertEquals(1, order.getItems().size());
        assertTrue(order.getItems().contains(anotherOrderItem));
        verify(orderItemRepository).findById(1L);
        verify(orderItemRepository).delete(orderItem);
        verify(util).changeTotalPrice(order);
        verify(orderRepository).save(order);
    }

    @Test
    @DisplayName("Изменение количества элемента заказа - проверка вызова Util.changeTotalPrice")
    void changeOrderItem_UtilChangeTotalPrice() {
        // Arrange
        Order updatedOrder = Order.builder()
            .id(1L)
            .items(orderItems)
            .status(OrderStatus.CREATED)
            .totalPrice(new BigDecimal("300.00"))
            .createDate(LocalDate.now())
            .build();
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(orderItem));
        when(util.changeTotalPrice(order)).thenReturn(updatedOrder);
        when(orderRepository.save(updatedOrder)).thenReturn(updatedOrder);
        when(util.getDto(userId, updatedOrder)).thenReturn(orderResponseDto);

        // Act
        OrderResponseDto result = orderItemService.changeOrderItem(1L, 3, userId);

        // Assert
        assertNotNull(result);
        verify(util).changeTotalPrice(order);
        verify(orderRepository).save(updatedOrder);
        verify(util).getDto(userId, updatedOrder);
    }

    @Test
    @DisplayName("Удаление элемента заказа - проверка вызова Util.changeTotalPrice")
    void removeOrderItem_UtilChangeTotalPrice() {
        // Arrange
        Order updatedOrder = Order.builder()
            .id(1L)
            .items(new ArrayList<>())
            .status(OrderStatus.CREATED)
            .totalPrice(BigDecimal.ZERO)
            .createDate(LocalDate.now())
            .build();
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(orderItem));
        when(util.changeTotalPrice(order)).thenReturn(updatedOrder);
        when(orderRepository.save(updatedOrder)).thenReturn(updatedOrder);

        // Act
        orderItemService.removeOrderItem(1L);

        // Assert
        verify(util).changeTotalPrice(order);
        verify(orderRepository).save(updatedOrder);
        verify(orderItemRepository).delete(orderItem);
    }
}
