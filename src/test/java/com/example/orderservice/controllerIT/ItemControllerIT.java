package com.example.orderservice.controllerIT;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.orderservice.IntegrationTest;
import com.example.orderservice.SharedPostgresContainer;
import com.example.orderservice.dto.ItemResponseDto;
import com.example.orderservice.dto.RequestDto;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
public class ItemControllerIT extends IntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    private ItemResponseDto createValidItemDto(String name, BigDecimal price) {
        return ItemResponseDto.builder()
            .name(name)
            .price(price)
            .build();
    }

    private RequestDto requestWithItemId(Long itemId) {
        return RequestDto.builder().itemId(itemId).build();
    }

    @Test
    @DisplayName("POST /auth/item/create-item — успешно создаёт товар")
    void createItem_Success() {
        ItemResponseDto dto = createValidItemDto("New Gaming Mouse", new BigDecimal("89.99"));

        webTestClient.post()
            .uri("/auth/item/create-item")
            .bodyValue(dto)
            .exchange()
            .expectStatus().isCreated()
            .expectBody().isEmpty();

        // Проверяем, что товар действительно создался
        webTestClient.get()
            .uri("/auth/item/get-all-items")
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(ItemResponseDto.class)
            .consumeWith(response -> {
                List<ItemResponseDto> items = response.getResponseBody();
                assertNotNull(items);
                assertTrue(items.stream().anyMatch(i -> "New Gaming Mouse".equals(i.getName())));
            });
    }

    @Test
    @DisplayName("POST /auth/item/create-item — валидация: name = null → 400")
    void createItem_Validation_NameNull() {
        ItemResponseDto invalid = ItemResponseDto.builder()
            .price(new BigDecimal("100.00"))
            .build(); // name == null → @NotNull

        webTestClient.post()
            .uri("/auth/item/create-item")
            .bodyValue(invalid)
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("POST /auth/item/create-item — валидация: price = null → 400")
    void createItem_Validation_PriceNull() {
        ItemResponseDto invalid = ItemResponseDto.builder()
            .name("Invalid Item")
            .build(); // price == null → @NotNull

        webTestClient.post()
            .uri("/auth/item/create-item")
            .bodyValue(invalid)
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("POST /auth/item/get-item — успешно возвращает товар по ID")
    void getItem_Success() {
        webTestClient.post()
            .uri("/auth/item/get-item")
            .bodyValue(requestWithItemId(1L)) // Laptop из data.sql
            .exchange()
            .expectStatus().isOk()
            .expectBody(ItemResponseDto.class)
            .consumeWith(response -> {
                ItemResponseDto item = response.getResponseBody();
                assertNotNull(item);
                assertEquals("Laptop Lenovo ThinkPad X1", item.getName());
                assertEquals(new BigDecimal("2500.00"), item.getPrice());
                assertNotNull(item.getId());
            });
    }

    @Test
    @DisplayName("POST /auth/item/get-item — товар не найден → 404")
    void getItem_NotFound() {
        webTestClient.post()
            .uri("/auth/item/get-item")
            .bodyValue(requestWithItemId(999L))
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/item/remove-item — успешно удаляет товар")
    void removeItem_Success() {
        // Сначала убедимся, что товар существует
        webTestClient.post()
            .uri("/auth/item/get-item")
            .bodyValue(requestWithItemId(5L)) // USB-C Cable
            .exchange()
            .expectStatus().isOk();

        webTestClient.post()
            .uri("/auth/item/remove-item")
            .bodyValue(requestWithItemId(5L))
            .exchange()
            .expectStatus().isNoContent()
            .expectBody().isEmpty();

        // После удаления — должен быть 404
        webTestClient.post()
            .uri("/auth/item/get-item")
            .bodyValue(requestWithItemId(5L))
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/item/remove-item — товар не найден → 404")
    void removeItem_NotFound() {
        webTestClient.post()
            .uri("/auth/item/remove-item")
            .bodyValue(requestWithItemId(999L))
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("GET /auth/item/get-all-items — возвращает список товаров")
    void getAllItems_Success() {
        webTestClient.get()
            .uri("/auth/item/get-all-items")
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(ItemResponseDto.class)
            .hasSize(5)
            .consumeWith(list -> {
                List<ItemResponseDto> items = list.getResponseBody();
                assertNotNull(items);
                assertTrue(items.stream().anyMatch(i -> i.getName().contains("Logitech")));
                assertTrue(items.stream().anyMatch(i -> i.getName().contains("Keychron")));
            });
    }

    @Test
    @DisplayName("POST /auth/item/update-item — успешно обновляет товар")
    void updateItem_Success() {
        ItemResponseDto updateDto = ItemResponseDto.builder()
            .id(3L) // Wireless Mouse
            .name("Wireless Mouse Logitech MX Master 3")
            .price(new BigDecimal("129.99"))
            .build();

        webTestClient.post()
            .uri("/auth/item/update-item")
            .bodyValue(updateDto)
            .exchange()
            .expectStatus().isOk();

        // Проверяем, что изменения применились
        webTestClient.post()
            .uri("/auth/item/get-item")
            .bodyValue(requestWithItemId(3L))
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("Wireless Mouse Logitech MX Master 3")
            .jsonPath("$.price").isEqualTo(129.99);
    }

    @Test
    @DisplayName("POST /auth/item/update-item — товар не найден → 404")
    void updateItem_NotFound() {
        ItemResponseDto updateDto = ItemResponseDto.builder()
            .id(999L)
            .name("Unknown")
            .price(new BigDecimal("1.00"))
            .build();

        webTestClient.post()
            .uri("/auth/item/update-item")
            .bodyValue(updateDto)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /auth/item/update-item — валидация: name пустой → 400")
    void updateItem_Validation_NameBlank() {
        ItemResponseDto invalid = ItemResponseDto.builder()
            .id(1L)
            .name(null)  // @NotNull + @NotBlank (если есть) или просто null
            .price(new BigDecimal("100"))
            .build();

        webTestClient.post()
            .uri("/auth/item/update-item")
            .bodyValue(invalid)
            .exchange()
            .expectStatus().isBadRequest();
    }

}
