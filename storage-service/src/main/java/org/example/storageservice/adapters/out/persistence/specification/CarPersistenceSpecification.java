package org.example.storageservice.adapters.out.persistence.specification;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.example.storageservice.adapters.out.persistence.entity.CarJpa;
import org.example.storageservice.adapters.out.persistence.entity.CarModelJpa;
import org.example.storageservice.adapters.out.persistence.entity.CarPartJpa;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CarPersistenceSpecification {

    public static Specification<CarJpa> priceLTOET(BigDecimal price) {
        return (root, query, cb) ->
                price == null ? null :
                        cb.lessThanOrEqualTo(root.get("priceAmount"), price);
    }

    public static Specification<CarJpa> priceGTOET(BigDecimal price) {
        return (root, query, cb) ->
                price == null ? null :
                        cb.greaterThanOrEqualTo(root.get("priceAmount"), price);
    }

    public static Specification<CarJpa> priceCurrency(String currency) {
        return (root, query, cb) ->
                currency == null || currency.isBlank() ? null :
                        cb.like(cb.lower(root.get("priceCurrency")), "%" + currency.toLowerCase() + "%");
    }

    public static Specification<CarJpa> hasModelId(UUID modelId) {
        return (root, query, cb) ->
                modelId == null ? null : cb.equal(root.get("model").get("id"), modelId);
    }

    public static Specification<CarJpa> hasBrand(String brand) {
        return (root, query, cb) -> {
            if (brand == null || brand.isBlank()) {
                return null;
            }

            assert query != null;
            Subquery<UUID> modelSubquery = query.subquery(UUID.class);
            Root<CarModelJpa> modelRoot = modelSubquery.from(CarModelJpa.class);

            modelSubquery.select(modelRoot.get("id"));
            modelSubquery.where(
                    cb.like(cb.lower(modelRoot.get("brand")), "%" + brand.toLowerCase() + "%")
            );

            return root.get("model").get("id").in(modelSubquery);
        };
    }

    public static Specification<CarJpa> hasExactParts(Map<String, UUID> parts) {
        return (root, query, cb) -> {
            if (parts == null || parts.isEmpty()) {
                return null;
            }

            query.distinct(true);

            List<Predicate> predicates = new ArrayList<>();

            Subquery<Long> countSubquery = query.subquery(Long.class);
            Root<CarPartJpa> countRoot = countSubquery.from(CarPartJpa.class);
            countSubquery.select(cb.count(countRoot));
            countSubquery.where(cb.equal(countRoot.get("car"), root));

            predicates.add(cb.equal(countSubquery, (long) parts.size()));

            for (Map.Entry<String, UUID> entry : parts.entrySet()) {
                Subquery<Long> existsSubquery = query.subquery(Long.class);
                Root<CarPartJpa> partRoot = existsSubquery.from(CarPartJpa.class);

                existsSubquery.select(cb.literal(1L));
                existsSubquery.where(
                        cb.equal(partRoot.get("car"), root),
                        cb.equal(partRoot.get("partType"), entry.getKey()),
                        cb.equal(partRoot.get("id"), entry.getValue())
                );

                predicates.add(cb.exists(existsSubquery));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
