package com.innowise.userservice.repository.specification;

import com.innowise.userservice.model.PaymentCard;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PaymentCardSpecificationTest {

    @Test
    void filterByNameAndSurname_ShouldBuildPredicates() {
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        Root<PaymentCard> root = mock(Root.class);
        Path<Object> userPath = mock(Path.class);
        Path<Object> namePath = mock(Path.class);
        Path<Object> surnamePath = mock(Path.class);
        Predicate base = mock(Predicate.class);
        Predicate namePredicate = mock(Predicate.class);
        Predicate surnamePredicate = mock(Predicate.class);
        Predicate combined = mock(Predicate.class);
        Predicate combined2 = mock(Predicate.class);
        Expression<String> lowerName = mock(Expression.class);
        Expression<String> lowerSurname = mock(Expression.class);

        when(cb.conjunction()).thenReturn(base);
        when(root.get("user")).thenReturn(userPath);
        when(userPath.get("name")).thenReturn(namePath);
        when(userPath.get("surname")).thenReturn(surnamePath);
        when(cb.lower(any())).thenReturn(lowerName, lowerSurname);
        when(cb.like(eq(lowerName), eq("%ev%"))).thenReturn(namePredicate);
        when(cb.like(eq(lowerSurname), eq("%te%"))).thenReturn(surnamePredicate);
        when(cb.and(base, namePredicate)).thenReturn(combined);
        when(cb.and(combined, surnamePredicate)).thenReturn(combined2);

        Specification<PaymentCard> spec = PaymentCardSpecification.filterByNameAndSurname("Ev", "Te");
        Predicate result = spec.toPredicate(root, query, cb);

        assertEquals(combined2, result);
    }

    @Test
    void filterByNameAndSurname_WhenBlank_ShouldReturnConjunction() {
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        Root<PaymentCard> root = mock(Root.class);
        Predicate base = mock(Predicate.class);

        when(cb.conjunction()).thenReturn(base);

        Specification<PaymentCard> spec = PaymentCardSpecification.filterByNameAndSurname("", null);
        Predicate result = spec.toPredicate(root, query, cb);

        assertEquals(base, result);
    }
}
