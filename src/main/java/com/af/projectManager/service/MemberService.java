package com.af.projectManager.service;

import com.af.projectManager.domain.Member;
import com.af.projectManager.domain.MemberRole;
import com.af.projectManager.dto.MemberDTO;
import com.af.projectManager.exception.ResourceNotFoundException;
import com.af.projectManager.external.MembersApiClient;
import com.af.projectManager.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Synchronizes members with the external members API and exposes them as
 * managed JPA entities so they can participate in project relationships.
 */
@Service
public class MemberService {

    private final MembersApiClient membersApiClient;
    private final MemberRepository memberRepository;

    public MemberService(MembersApiClient membersApiClient, MemberRepository memberRepository) {
        this.membersApiClient = membersApiClient;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Member resolve(Long memberId) {
        if (memberId == null) {
            throw new IllegalArgumentException("memberId é obrigatório");
        }
        MemberDTO dto = membersApiClient.findById(memberId);
        if (dto == null) {
            throw new ResourceNotFoundException("Membro não encontrado na API externa: " + memberId);
        }
        Member member = memberRepository.findById(dto.id()).orElseGet(() -> {
            Member m = new Member();
            m.setId(dto.id());
            return m;
        });
        member.setName(dto.nome());
        member.setAtribuicao(dto.atribuicao());
        member.setRole(MemberRole.fromAtribuicao(dto.atribuicao()));
        return memberRepository.save(member);
    }
}
