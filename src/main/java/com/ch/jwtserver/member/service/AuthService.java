package com.ch.jwtserver.member.service;

import com.ch.jwtserver.member.dto.MemberRequest;
import com.ch.jwtserver.member.entity.Member;
import com.ch.jwtserver.member.repository.MemberRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

@Service
@Transactional
public class AuthService implements UserDetailsService {
    //jpa repository에 일 시키기
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(MemberRepository memberRepository, PasswordEncoder passwordEncoder){
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }
    // 시큐리티가 인증 시 이 메서드를 호출합니다.
    @Override
    public UserDetails loadUserByUsername(String homepageId) throws UsernameNotFoundException {
        Member member = memberRepository.findByHomepageId(homepageId)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + homepageId));

        return org.springframework.security.core.userdetails.User.builder()
                .username(member.getHomepageId())
                .password(member.getPassword()) // DB에 암호화된 비밀번호
                .roles("USER") // 권한 설정
                .build();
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
