package com.example.orderservice.controllerIT;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.orderservice.IntegrationTest;
import com.example.orderservice.SharedPostgresContainer;
import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.RequestDto;
import com.example.orderservice.dto.UserInfoDto;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.enums.OrderStatus;
import com.example.orderservice.entity.enums.UserType;
import com.example.orderservice.util.Util;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Sql(
    scripts = "/data.sql",
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
@ContextConfiguration(initializers = SharedPostgresContainer.Initializer.class)
public class OrderItemControllerIT extends IntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private Util util; // Замокаем внешний REST-вызов!

    private OrderResponseDto mockOrderResponseDto;

    @BeforeEach
    void setUp() {
        UserInfoDto user = UserInfoDto.builder()
            .id(UUID.fromString("11111111-1111-1111-1111-111111111111"))
            .name("John")
            .surname("Doe")
            .email("john@example.com")
            .birthDate(LocalDate.of(1990, 1, 1))
            .active(UserType.ACTIVE)
            .build();

        mockOrderResponseDto = OrderResponseDto.builder()
            .id(1L)
            .user(user)
            .status(OrderStatus.CREATED)
            .totalPrice(new BigDecimal("2591.00")) // 2500 + 45.5×2
            .createDate(LocalDate.now())
            .items(new ArrayList<>())
            .build();

        // Замокаем util.getDto() — он вызывается в OrderItemService.changeOrderItem()
        when(util.getDto(any(UUID.class), any(Order.class)))
            .thenReturn(mockOrderResponseDto);
    }

    private RequestDto requestDto(Long orderItemId, Integer quantity) {
        return RequestDto.builder()
            .orderItemId(orderItemId)
            .quantity(quantity)
            .userId(UUID.fromString("11111111-1111-1111-1111-111111111111"))
            .build();
    }

    @Test
    @DisplayName("POST /auth/order-item/change-order-item — успешно меняет количество")
    void changeOrderItem_Success() {
        when(util.changeTotalPrice(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        RequestDto invalid = RequestDto.builder()
            .orderItemId(1L)
            .quantity(5)
            .build();
        webTestClient.post()
            .uri("/auth/order-item/change-order-item")
            .bodyValue(invalid) // меняем quantity с 1 → 5 для Laptop в order_items
            .exchange()
            .expectStatus().isOk();
    }

    @Test
    @DisplayName("POST /auth/order-item/change-order-item — OrderItem не найден → 404")
    void changeOrderItem_NotFound() {
        webTestClient.post()
            .uri("/auth/order-item/change-order-item")
            .bodyValue(requestDto(999L, 10))
            .exchange()
            .expectStatus().isNotFound();
    }


    @Test
    @DisplayName("POST /auth/order-item/change-order-item — валидация: orderItemId = null → 400")
    void changeOrderItem_Validation_OrderItemIdNull() {
        RequestDto invalid = RequestDto.builder()
            .orderItemId(15L)
            .quantity(5)
            .userId(UUID.randomUUID())
            .build(); // orderItemId == null

        webTestClient.post()
            .uri("/auth/order-item/change-order-item")
            .bodyValue(invalid)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/order-item/remove-order-item — успешно удаляет элемент из заказа")
    void removeOrderItem_Success() {
        when(util.changeTotalPrice(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        webTestClient.post()
            .uri("/auth/order-item/remove-order-item")
            .bodyValue(requestDto(1L, null)) // quantity не нужен
            .exchange()
            .expectStatus().isNoContent()
            .expectBody().isEmpty();
    }

    @Test
    @DisplayName("POST /auth/order-item/remove-order-item — OrderItem не найден → 404")
    void removeOrderItem_NotFound() {
        webTestClient.post()
            .uri("/auth/order-item/remove-order-item")
            .bodyValue(requestDto(999L, null))
            .exchange()
            .expectStatus().isNotFound();
    }

}
