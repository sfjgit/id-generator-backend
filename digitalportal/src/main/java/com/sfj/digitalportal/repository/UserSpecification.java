package com.sfj.digitalportal.repository;

import com.sfj.digitalportal.entity.User;
import com.sfj.digitalportal.dto.UserSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;

public class UserSpecification {

    public static Specification<User> byCriteria(UserSearchCriteria criteria) {
        return (root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();

            if (criteria.getSearch() != null && !criteria.getSearch().isBlank()) {
                var searchPattern = "%" + criteria.getSearch().trim().toLowerCase() + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("name")), searchPattern),
                        builder.like(builder.lower(root.get("username")), searchPattern),
                        builder.like(builder.lower(root.get("email")), searchPattern),
                        builder.like(builder.lower(root.get("department")), searchPattern)
                ));
            }

            if (criteria.getRole() != null && !criteria.getRole().isBlank()) {
                predicates.add(builder.equal(root.get("role"), criteria.getRole()));
            }

            if (criteria.getDepartment() != null && !criteria.getDepartment().isBlank()) {
                predicates.add(builder.equal(root.get("department"), criteria.getDepartment()));
            }

            if (criteria.getStatus() != null && !criteria.getStatus().isBlank()) {
                predicates.add(builder.equal(root.get("status"), criteria.getStatus()));
            }

            predicates.add(builder.isFalse(root.get("deleted")));

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
