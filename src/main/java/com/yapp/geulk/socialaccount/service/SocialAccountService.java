package com.yapp.geulk.socialaccount.service;

import com.yapp.geulk.global.common.KoreanTime;
import com.yapp.geulk.member.domain.Member;
import com.yapp.geulk.member.repository.MemberRepository;
import com.yapp.geulk.socialaccount.domain.SocialAccount;
import com.yapp.geulk.socialaccount.domain.SocialProvider;
import com.yapp.geulk.socialaccount.repository.SocialAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SocialAccountService {

    private final SocialAccountRepository socialAccountRepository;
    private final MemberRepository memberRepository;

    private final KoreanTime koreanTime;

    @Transactional
    public Member registerMember(
            SocialProvider provider,
            String providerUserId
    ) {
        Member member = memberRepository.save(Member.create(koreanTime.now()));
        socialAccountRepository.save(SocialAccount.create(member, provider, providerUserId));
        return member;
    }
}
