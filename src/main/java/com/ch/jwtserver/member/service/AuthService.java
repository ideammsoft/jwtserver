package com.ch.jwtserver.member.service;

import com.ch.jwtserver.member.dto.MemberRequest;
import com.ch.jwtserver.member.entity.Member;
import com.ch.jwtserver.member.repository.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

@Service
public class AuthService {
    //jpa repository에 일 시키기
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(MemberRepository memberRepository, PasswordEncoder passwordEncoder){
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Member regist(@RequestBody MemberRequest memberRequest){
        Member m = new Member();
        m.setHomepageId(memberRequest.getHomepageId());
        m.setPassword(passwordEncoder.encode(memberRequest.getPassword()));
        m.setName(memberRequest.getName());
        return memberRepository.save(m);
    }

    //회원1명 가져오기
    @Transactional(readOnly = true)
    public Member findByHomepageId(String homepageId){
        return memberRepository.findByHomepageId(homepageId).orElseThrow(()->new IllegalArgumentException("존재하지 않는 회원입니다"));
    }

    //PasswordEncoder를 이용하여, 그냥 날것이 raw password와 db비교하기
    public boolean matchPassword(String rawPassword, Member member){
        return passwordEncoder.matches(rawPassword, member.getPassword()); //앞자리 날것, 뒷자리 암호화된
    }
}
