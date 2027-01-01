package com.yapp.geulk.room.support;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class InviteCodeProvider {

    private static final int CODE_LENGTH = 8;
    private static final String CODE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final SecureRandom secureRandom = new SecureRandom();

    public String createInviteCode() {
        return secureRandom.ints(CODE_LENGTH, 0, CODE_CHARACTERS.length())
                .mapToObj(index -> String.valueOf(CODE_CHARACTERS.charAt(index)))
                .collect(Collectors.joining());
    }
}
