package com.example.orderservice.util.specification;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.enums.OrderStatus;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class OrderSpecifications {

    public static Specification<Order> withFilters(
        UUID userId,
        List<OrderStatus> statuses,
        LocalDate createDateFrom,
        LocalDate createDateTo) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            //predicates.add(cb.isFalse(root.get("deleted")));

            if (userId != null) {
                predicates.add(cb.equal(root.get("userId"), userId));
            }

            if (statuses != null && !statuses.isEmpty()) {
                predicates.add(root.get("status").in(statuses));
            }

            if (createDateFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createDate"), createDateFrom));
            }
            if (createDateTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createDate"), createDateTo));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Order> adminFilters(List<OrderStatus> statuses,
        LocalDate from,
        LocalDate to) {
        return withFilters(null, statuses, from, to);
    }

    public static Specification<Order> userOrders(UUID userId,
        List<OrderStatus> statuses,
        LocalDate from,
        LocalDate to) {
        return withFilters(userId, statuses, from, to);
    }

}
