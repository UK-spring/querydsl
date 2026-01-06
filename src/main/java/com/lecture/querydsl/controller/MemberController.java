package com.lecture.querydsl.controller;

import com.lecture.querydsl.dto.MemberSearchCondition;
import com.lecture.querydsl.dto.MemberTeamDto;
import com.lecture.querydsl.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {
    
    private final MemberRepository memberRepository;
    
    @GetMapping("/search")
    public List<MemberTeamDto> searchMember(MemberSearchCondition condition) {
        return memberRepository.searchMemberTeam(condition);
    }
    
    @GetMapping("/search/page")
    public Page<MemberTeamDto> searchMemberPage(MemberSearchCondition condition, Pageable pageable) {
        return memberRepository.searchPageComplex(condition, pageable);
    }
}
