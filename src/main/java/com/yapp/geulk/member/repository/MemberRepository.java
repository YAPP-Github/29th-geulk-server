package com.yapp.geulk.member.repository;

import com.yapp.geulk.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {}
