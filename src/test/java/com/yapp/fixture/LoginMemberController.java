package com.yapp.fixture;

import com.yapp.geulk.global.auth.LoginMember;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginMemberController {

    @GetMapping("/api/v1/test/login-member")
    public Long getLoginMember(@LoginMember Long memberId) {
        return memberId;
    }
}
