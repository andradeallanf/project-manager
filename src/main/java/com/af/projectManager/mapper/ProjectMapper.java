package com.af.projectManager.mapper;

import com.af.projectManager.domain.Member;
import com.af.projectManager.domain.Project;
import com.af.projectManager.domain.RiskLevel;
import com.af.projectManager.dto.MemberDTO;
import com.af.projectManager.dto.ProjectResponseDTO;
import java.util.List;

public final class ProjectMapper {

    private ProjectMapper() {
    }

    public static MemberDTO toMemberDTO(Member member) {
        if (member == null) {
            return null;
        }
        return new MemberDTO(member.getId(), member.getName(), member.getAtribuicao());
    }

    public static ProjectResponseDTO toResponseDTO(Project project, RiskLevel riskLevel) {
        List<MemberDTO> memberDTOs = project.getMembers().stream()
                .map(ProjectMapper::toMemberDTO)
                .toList();
        return new ProjectResponseDTO(
                project.getId(),
                project.getName(),
                project.getStartDate(),
                project.getExpectedEndDate(),
                project.getActualEndDate(),
                project.getTotalBudget(),
                project.getDescription(),
                toMemberDTO(project.getManager()),
                project.getStatus(),
                riskLevel,
                memberDTOs
        );
    }
}
