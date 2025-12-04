package com.example.orderservice.controllerIT;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
import java.util.List;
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
public class OrderControllerIT extends IntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private Util util;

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
            .totalPrice(new BigDecimal("100.00"))
            .createDate(LocalDate.now())
            .items(new ArrayList<>())
            .build();

        when(util.getDto(any(UUID.class), any(Order.class)))
            .thenReturn(mockOrderResponseDto);

        when(util.getDtoList(any(UUID.class), anyList()))
            .thenReturn(List.of(mockOrderResponseDto));
    }

    private RequestDto base(UUID userId) {
        return RequestDto.builder()
            .userId(userId)
            .build();
    }

    @Test
    @DisplayName("POST /auth/order/create-order — успешно создаёт заказ")
    void createOrder_Success() {
        RequestDto req = base(UUID.fromString("11111111-1111-1111-1111-111111111111"));

        webTestClient.post()
            .uri("/auth/order/create-order")
            .bodyValue(req)
            .exchange()
            .expectStatus().isCreated();
    }

    @Test
    @DisplayName("POST /auth/order/remove-order — успешно удаляет заказ")
    void removeOrder_Success() {
        webTestClient.post()
            .uri("/auth/order/remove-order")
            .bodyValue(1L)
            .exchange()
            .expectStatus().isNoContent()
            .expectBody().isEmpty();
    }

    @Test
    @DisplayName("POST /auth/order/remove-order — заказ не найден → 404")
    void removeOrder_NotFound() {
        webTestClient.post()
            .uri("/auth/order/remove-order")
            .bodyValue(999L)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/order/change-order-status — успешно меняет статус")
    void changeOrderStatus_Success() {
        RequestDto req = RequestDto.builder()
            .userId(UUID.fromString("11111111-1111-1111-1111-111111111111"))
            .orderId(1L)
            .status(OrderStatus.PAID)
            .build();

        webTestClient.post()
            .uri("/auth/order/change-order-status")
            .bodyValue(req)
            .exchange()
            .expectStatus().isOk();
    }

    @Test
    @DisplayName("POST /auth/order/change-order-status — заказ не найден → 404")
    void changeOrderStatus_NotFound() {
        RequestDto req = RequestDto.builder()
            .userId(UUID.randomUUID())
            .orderId(999L)
            .status(OrderStatus.PAID)
            .build();

        webTestClient.post()
            .uri("/auth/order/change-order-status")
            .bodyValue(req)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/order/add-order-item — order не найден → 404")
    void addOrderItem_OrderNotFound() {
        RequestDto req = RequestDto.builder()
            .orderId(999L)
            .itemId(1L)
            .quantity(1)
            .userId(UUID.randomUUID())
            .build();

        webTestClient.post()
            .uri("/auth/order/add-order-item")
            .bodyValue(req)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/order/add-order-item — item не найден → 404")
    void addOrderItem_ItemNotFound() {
        RequestDto req = RequestDto.builder()
            .orderId(1L)
            .itemId(999L)
            .quantity(1)
            .userId(UUID.randomUUID())
            .build();

        webTestClient.post()
            .uri("/auth/order/add-order-item")
            .bodyValue(req)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/order/get-order — успешно получает заказ")
    void getOrder_Success() {
        RequestDto req = RequestDto.builder()
            .orderId(1L)
            .userId(UUID.fromString("11111111-1111-1111-1111-111111111111"))
            .build();

        webTestClient.post()
            .uri("/auth/order/get-order")
            .bodyValue(req)
            .exchange()
            .expectStatus().isOk();
    }

    @Test
    @DisplayName("POST /auth/order/get-order — заказ не найден → 404")
    void getOrder_NotFound() {
        RequestDto req = RequestDto.builder()
            .orderId(999L)
            .userId(UUID.randomUUID())
            .build();

        webTestClient.post()
            .uri("/auth/order/get-order")
            .bodyValue(req)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/order/get-list-order — получает список заказов")
    void getListOrder_Success() {
        RequestDto req = base(UUID.fromString("11111111-1111-1111-1111-111111111111"));

        webTestClient.post()
            .uri("/auth/order/get-list-order")
            .bodyValue(req)
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(OrderResponseDto.class)
            .hasSize(1);
    }

    @Test
    @DisplayName("POST /auth/order/get-orders-from-date — успешно получает нужные записи")
    void getOrdersFromDate_Success() {
        RequestDto req = RequestDto.builder()
            .userId(UUID.fromString("11111111-1111-1111-1111-111111111111"))
            .createDateFrom(LocalDate.of(2024, 1, 1))
            .createDateTo(LocalDate.of(2025, 1, 1))
            .build();

        webTestClient.post()
            .uri(uriBuilder ->
                uriBuilder.path("/auth/order/get-orders-from-date")
                    .query("page=0&size=20")
                    .build())
            .bodyValue(req)
            .exchange()
            .expectStatus().isOk();
    }

}
