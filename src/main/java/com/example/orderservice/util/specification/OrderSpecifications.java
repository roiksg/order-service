package com.example.orderservice.util.specification;

import com.example.orderservice.entity.Order;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class OrderSpecifications {

    public static Specification<Order> withFilters(
        UUID userId,
        LocalDate createDateFrom,
        LocalDate createDateTo) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            //predicates.add(cb.isFalse(root.get("deleted")));

            if (userId != null) {
                predicates.add(cb.equal(root.get("userId"), userId));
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

    public static Specification<Order> adminFilters(LocalDate from,
        LocalDate to) {
        return withFilters(null, from, to);
    }

    public static Specification<Order> userOrders(UUID userId,
        LocalDate from,
        LocalDate to) {
        return withFilters(userId, from, to);
    }

}
