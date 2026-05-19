package com.af.projectManager.repository;

import com.af.projectManager.domain.Project;
import com.af.projectManager.domain.ProjectStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    @Query("""
            SELECT COUNT(DISTINCT p)
            FROM Project p LEFT JOIN p.members m
            WHERE (m.id = :memberId OR p.manager.id = :memberId)
              AND p.status NOT IN (com.af.projectManager.domain.ProjectStatus.ENCERRADO,
                                   com.af.projectManager.domain.ProjectStatus.CANCELADO)
              AND (:excludeProjectId IS NULL OR p.id <> :excludeProjectId)
            """)
    long countActiveProjectsForMember(@Param("memberId") Long memberId,
                                      @Param("excludeProjectId") Long excludeProjectId);

    @Query("""
            SELECT DISTINCT m.id FROM Project p JOIN p.members m
            """)
    List<Long> findAllDistinctMemberIds();

    List<Project> findAllByStatus(ProjectStatus status);
}
