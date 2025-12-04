package com.example.orderservice.service;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.UserInfoDto;
import com.example.orderservice.entity.Item;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.enums.OrderStatus;
import com.example.orderservice.entity.enums.UserType;
import com.example.orderservice.exeption.NotFoundException;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.repositiry.ItemRepository;
import com.example.orderservice.repositiry.OrderItemRepository;
import com.example.orderservice.repositiry.OrderRepository;
import com.example.orderservice.service.impl.OrderServiceImpl;
import com.example.orderservice.util.ExceptionMessage;
import com.example.orderservice.util.Util;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderServiceImpl — unit-тесты")
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private OrderItemRepository orderItemRepository;
    @Mock private OrderMapper orderMapper;
    @Mock private Util util;

    @InjectMocks
    private OrderServiceImpl orderService;

    private UUID userId;
    private Order order;
    private Item item;
    private OrderResponseDto orderResponseDto;
    private UserInfoDto userInfoDto;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        item = Item.builder()
            .id(10L)
            .name("Test Item")
            .price(new BigDecimal("150.00"))
            .build();

        order = Order.builder()
            .id(1L)
            .userId(userId)
            .status(OrderStatus.CREATED)
            .totalPrice(BigDecimal.ZERO)
            .createDate(LocalDate.now())
            .items(new ArrayList<>())
            .deleted(false)
            .build();

        userInfoDto = UserInfoDto.builder()
            .id(userId)
            .name("Ivan")
            .surname("Ivanov")
            .email("ivan@example.com")
            .birthDate(LocalDate.of(1990, 1, 1))
            .active(UserType.ACTIVE)
            .build();

        orderResponseDto = OrderResponseDto.builder()
            .id(1L)
            .user(userInfoDto)
            .status(OrderStatus.CREATED)
            .totalPrice(BigDecimal.ZERO)
            .createDate(LocalDate.now())
            .items(new ArrayList<>())
            .build();
    }

    @Test
    @DisplayName("createOrder — успешное создание заказа")
    void createOrder_Success() {
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.createOrder(userId);

        verify(orderRepository).save(argThat(o ->
            o.getUserId().equals(userId) &&
                o.getStatus() == OrderStatus.CREATED &&
                !o.isDeleted()
        ));
    }

    @Test
    @DisplayName("removeOrder — успешное мягкое удаление")
    void removeOrder_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.removeOrder(1L);

        assertTrue(order.isDeleted());
        verify(orderRepository).save(order);
    }

    @Test
    @DisplayName("removeOrder — заказ не найден")
    void removeOrder_NotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> orderService.removeOrder(99L));

        assertEquals(ExceptionMessage.ORDER_NOT_FOUND_BY_ID.getDescription(), ex.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("changeOrderStatus — успешное изменение статуса")
    void changeOrderStatus_Success() {
        OrderStatus dto = OrderStatus.PAID;
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(util.getDto(eq(userId), any(Order.class))).thenReturn(orderResponseDto);

        OrderResponseDto result = orderService.changeOrderStatus(1L, dto, userId);

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(orderResponseDto, result);
        verify(orderRepository).save(order);
        verify(util).getDto(userId, order);
    }

    @Test
    @DisplayName("changeOrderStatus — заказ не найден")
    void changeOrderStatus_NotFound() {
        OrderStatus dto = OrderStatus.PAID;
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> orderService.changeOrderStatus(1L, dto, userId));

        assertEquals(ExceptionMessage.ORDER_NOT_FOUND_BY_ID.getDescription(), ex.getMessage());
        verify(util, never()).getDto(any(), any());
    }

    @Test
    @DisplayName("addOrderItem — успешное добавление товара в заказ")
    void addOrderItem_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(orderItemRepository.save(any(OrderItem.class))).thenAnswer(i -> i.getArgument(0));
        when(util.changeTotalPrice(eq(order), anyList())).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setTotalPrice(new BigDecimal("300.00")); // 2 × 150
            return o;
        });
        when(util.getDto(userId, order)).thenReturn(orderResponseDto);

        OrderResponseDto result = orderService.addOrderItem(1L, 10L, 2, userId);

        assertEquals(1, order.getItems().size());
        OrderItem added = order.getItems().get(0);
        assertEquals(item, added.getItem());
        assertEquals(2, added.getQuantity());
        assertEquals(new BigDecimal("300.00"), order.getTotalPrice());

        verify(orderItemRepository).save(added);
        verify(orderRepository).save(order);
        verify(util).getDto(userId, order);
        assertEquals(orderResponseDto, result);
    }

    @Test
    @DisplayName("addOrderItem — заказ не найден")
    void addOrderItem_OrderNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> orderService.addOrderItem(1L, 10L, 2, userId));

        assertEquals(ExceptionMessage.ORDER_NOT_FOUND_BY_ID.getDescription(), ex.getMessage());
        verify(itemRepository, never()).findById(any());
    }

    @Test
    @DisplayName("addOrderItem — товар не найден")
    void addOrderItem_ItemNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> orderService.addOrderItem(1L, 10L, 2, userId));

        assertEquals(ExceptionMessage.ITEM_NOT_FOUND_BY_ID.getDescription(), ex.getMessage());
        verify(orderItemRepository, never()).save(any());
    }

    @Test
    @DisplayName("getOrder — успешное получение заказа")
    void getOrder_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(util.getDto(userId, order)).thenReturn(orderResponseDto);

        OrderResponseDto result = orderService.getOrder(1L, userId);

        assertEquals(orderResponseDto, result);
        verify(util).getDto(userId, order);
    }

    @Test
    @DisplayName("getOrder — заказ не найден")
    void getOrder_NotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> orderService.getOrder(1L, userId));

        assertEquals(ExceptionMessage.ORDER_NOT_FOUND_BY_ID.getDescription(), ex.getMessage());
        verify(util, never()).getDto(any(), any());
    }

    @Test
    @DisplayName("getListOrder — успешное получение списка заказов пользователя")
    void getListOrder_Success() {
        List<Order> orders = List.of(order);
        List<OrderResponseDto> dtoList = List.of(orderResponseDto);

        when(orderRepository.findAllWhereUser(userId)).thenReturn(orders);
        when(util.getDtoList(userId, orders)).thenReturn(dtoList);

        List<OrderResponseDto> result = orderService.getListOrder(userId);

        assertEquals(1, result.size());
        assertEquals(dtoList, result);
        verify(util).getDtoList(userId, orders);
    }

    @Test
    @DisplayName("getListOrder — пустой список")
    void getListOrder_Empty() {
        when(orderRepository.findAllWhereUser(userId)).thenReturn(List.of());
        when(util.getDtoList(userId, List.of())).thenReturn(List.of());

        List<OrderResponseDto> result = orderService.getListOrder(userId);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getOrdersFromDate — фильтрация по датам")
    void getOrdersFromDate_ByDates_Success() {
        LocalDate from = LocalDate.now().minusDays(7);
        LocalDate to = LocalDate.now();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> page = new PageImpl<>(List.of(order), pageable, 1);

        when(orderRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderMapper.toDto(order)).thenReturn(orderResponseDto);

        Page<OrderResponseDto> result = orderService.getOrdersFromDate(userId, from, to, pageable);

        assertEquals(1, result.getContent().size());
        verify(orderRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("getOrdersFromDate — без фильтров (только userId)")
    void getOrdersFromDate_NoDateFilters_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> page = new PageImpl<>(List.of(order), pageable, 1);

        when(orderRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderMapper.toDto(order)).thenReturn(orderResponseDto);

        Page<OrderResponseDto> result = orderService.getOrdersFromDate(userId, null, null, pageable);

        assertFalse(result.isEmpty());
        verify(orderRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("getOrdersFromDate — пустая страница")
    void getOrdersFromDate_EmptyResult() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> emptyPage = Page.empty(pageable);

        when(orderRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

        Page<OrderResponseDto> result = orderService.getOrdersFromDate(userId, LocalDate.now(), LocalDate.now().plusDays(1), pageable);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    @DisplayName("getOrdersFromDate — pageable передаётся корректно")
    void getOrdersFromDate_PageablePassedCorrectly() {
        Pageable pageable = PageRequest.of(2, 20, Sort.by("createDate").descending());
        Page<Order> page = new PageImpl<>(List.of(order), pageable, 1);

        when(orderRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderMapper.toDto(order)).thenReturn(orderResponseDto);

        orderService.getOrdersFromDate(userId, null, null, pageable);

        verify(orderRepository).findAll(any(Specification.class), eq(pageable));
    }
}
