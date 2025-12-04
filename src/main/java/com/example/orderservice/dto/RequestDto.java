package com.example.orderservice.dto;

import com.example.orderservice.entity.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDate;
import java.util.UUID;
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
public class RequestDto {

    private UUID userId;
    private Long orderId;
    private Long itemId;
    private Long orderItemId;
    private Integer quantity;
    @JsonFormat(pattern = "dd.MM.yyyy")
    private LocalDate createDateFrom;
    @JsonFormat(pattern = "dd.MM.yyyy")
    private LocalDate createDateTo;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
}
