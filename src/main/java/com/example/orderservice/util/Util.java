package com.example.orderservice.util;

import static com.example.orderservice.util.ExceptionMessage.USER_NOT_FOUND_BY_ID;

import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.dto.UserInfoDto;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exeption.ExternalServiceException;
import com.example.orderservice.exeption.NotFoundException;
import com.example.orderservice.mapper.OrderMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class Util {

    private static final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();
    private static final ObjectMapper mapper = new ObjectMapper()
        .findAndRegisterModules();
    private final OrderMapper orderMapper;

    static String url = "http://localhost:8092/auth/user/get-user";

    public Util(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    public static UserInfoDto sendRequestSync(UUID userId) {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .header("id", userId.toString())
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();

        HttpResponse<String> response;
        try {
            response = client.send(request,
                HttpResponse.BodyHandlers.ofString());
        } catch (NotFoundException e) {
            throw new NotFoundException(USER_NOT_FOUND_BY_ID.getDescription());
        } catch (IOException e) {
            throw new ExternalServiceException("Failed to connect to user service: " + e.getMessage());
        } catch (InterruptedException e) {
            throw new ExternalServiceException("Request to user service was interrupted");
        }

        try {
            return mapper.readValue(response.body(), UserInfoDto.class);
        }catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse user response: " + e.getMessage());
        }

    }

    public OrderResponseDto getDto (UUID userId, Order order) {
        OrderResponseDto orderResponseDto = new OrderResponseDto();
        orderResponseDto.setUser(sendRequestSync(userId));
        orderResponseDto = orderMapper.toDto(order);
        return orderResponseDto;
    }

    public List<OrderResponseDto> getDtoList (UUID userId, List<Order> order) {
        List<OrderResponseDto> orderResponseDto = orderMapper.toListDto(order);
        UserInfoDto userInfoDto = sendRequestSync(userId);
        List<OrderResponseDto> updated = orderResponseDto.stream()
            .peek(x -> x.setUser(userInfoDto))
            .toList();
        return updated;
    }

    public Order changeTotalPrice(Order order) {
        List<OrderItem> listOrderItem =  order.getItems();
        order.setTotalPrice(listOrderItem.stream().map(x -> x.getItem().getPrice().multiply(
            BigDecimal.valueOf(x.getQuantity()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        return order;
    }
    public Order changeTotalPrice(Order order, List<OrderItem> list) {
        List<OrderItem> listOrderItem =  list;
        order.setTotalPrice(listOrderItem.stream().map(x -> x.getItem().getPrice().multiply(
            BigDecimal.valueOf(x.getQuantity()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        return order;
    }

}
