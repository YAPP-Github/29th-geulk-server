package com.yapp.geulk.room.support;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InviteCodeProviderTest {

    private final InviteCodeProvider inviteCodeProvider = new InviteCodeProvider();

    @Test
    @DisplayName("코드는 영숫자 8자다")
    void createInviteCode() {
        assertThat(Stream.generate(inviteCodeProvider::createInviteCode).limit(100))
                .allMatch(inviteCode -> inviteCode.matches("[A-Za-z0-9]{8}"));
    }

    @Test
    @DisplayName("코드는 매번 다르다")
    void createDifferentInviteCode() {
        assertThat(Stream.generate(inviteCodeProvider::createInviteCode).limit(100))
                .doesNotHaveDuplicates();
    }
}
