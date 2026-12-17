package com.innowise.userservice.repository.specification;

import com.innowise.userservice.model.PaymentCard;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class PaymentCardSpecification {
    public static Specification<PaymentCard> filterByNameAndSurname(String name, String surname) {
        return (root, query, criteriaBuilder) -> {
            var predicate = criteriaBuilder.conjunction();

            if (StringUtils.hasText(name)) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("user").get("name")), "%" + name.toLowerCase() + "%"));
            }

            if (StringUtils.hasText(surname)) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("user").get("surname")), "%" + surname.toLowerCase() + "%"));
            }

            return predicate;
        };
    }
}
