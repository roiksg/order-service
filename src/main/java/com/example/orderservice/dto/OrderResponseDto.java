package com.example.orderservice.dto;

import com.example.orderservice.entity.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderResponseDto {

    private Long id;
    private UserInfoDto user;
    @NotNull
    private OrderStatus status;
    private BigDecimal totalPrice;
    @NotNull
    private LocalDate createDate;
    private List<OrderItemResponseDto> items = new ArrayList<>();

}
