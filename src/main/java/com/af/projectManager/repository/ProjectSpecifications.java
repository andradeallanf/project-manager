package com.af.projectManager.repository;

import com.af.projectManager.domain.Project;
import com.af.projectManager.dto.ProjectFilterDTO;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class ProjectSpecifications {

    private ProjectSpecifications() {
    }

    public static Specification<Project> from(ProjectFilterDTO filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter == null) {
                return cb.conjunction();
            }
            if (filter.name() != null && !filter.name().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.name().toLowerCase() + "%"));
            }
            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }
            if (filter.managerId() != null) {
                predicates.add(cb.equal(root.get("manager").get("id"), filter.managerId()));
            }
            if (filter.startDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), filter.startDateFrom()));
            }
            if (filter.startDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("startDate"), filter.startDateTo()));
            }
            if (filter.minBudget() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalBudget"), filter.minBudget()));
            }
            if (filter.maxBudget() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalBudget"), filter.maxBudget()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
