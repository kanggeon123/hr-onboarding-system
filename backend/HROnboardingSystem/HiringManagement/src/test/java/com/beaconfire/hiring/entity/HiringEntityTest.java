package com.beaconfire.hiring.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class HiringEntityTest {

    // -----------------------------------------------------------------------
    // ApplicationWorkFlow — setters / getters
    // -----------------------------------------------------------------------

    @Test
    void applicationWorkFlow_settersAndGetters() {
        LocalDateTime now = LocalDateTime.of(2026, 5, 27, 10, 0);

        ApplicationWorkFlow w = new ApplicationWorkFlow();
        w.setId(1);
        w.setEmployeeID("emp-001");
        w.setStatus("PENDING");
        w.setApplicationType("ONBOARDING");
        w.setComment("Awaiting review");
        w.setCreateDate(now);
        w.setLastModificationDate(now);

        assertThat(w.getId()).isEqualTo(1);
        assertThat(w.getEmployeeID()).isEqualTo("emp-001");
        assertThat(w.getStatus()).isEqualTo("PENDING");
        assertThat(w.getApplicationType()).isEqualTo("ONBOARDING");
        assertThat(w.getComment()).isEqualTo("Awaiting review");
        assertThat(w.getCreateDate()).isEqualTo(now);
        assertThat(w.getLastModificationDate()).isEqualTo(now);
    }

    @Test
    void applicationWorkFlow_equalsAndHashCode_sameFields() {
        LocalDateTime time = LocalDateTime.of(2026, 5, 27, 10, 0);

        ApplicationWorkFlow w1 = new ApplicationWorkFlow();
        w1.setId(1);
        w1.setEmployeeID("emp-001");
        w1.setStatus("PENDING");
        w1.setApplicationType("ONBOARDING");
        w1.setCreateDate(time);
        w1.setLastModificationDate(time);

        ApplicationWorkFlow w2 = new ApplicationWorkFlow();
        w2.setId(1);
        w2.setEmployeeID("emp-001");
        w2.setStatus("PENDING");
        w2.setApplicationType("ONBOARDING");
        w2.setCreateDate(time);
        w2.setLastModificationDate(time);

        assertThat(w1).isEqualTo(w2);
        assertThat(w1.hashCode()).isEqualTo(w2.hashCode());
    }

    @Test
    void applicationWorkFlow_notEqual_whenIdDiffers() {
        ApplicationWorkFlow w1 = new ApplicationWorkFlow();
        w1.setId(1);
        w1.setEmployeeID("emp-001");

        ApplicationWorkFlow w2 = new ApplicationWorkFlow();
        w2.setId(2);
        w2.setEmployeeID("emp-001");

        assertThat(w1).isNotEqualTo(w2);
    }

    @Test
    void applicationWorkFlow_toString_containsFields() {
        ApplicationWorkFlow w = new ApplicationWorkFlow();
        w.setId(42);
        w.setEmployeeID("emp-042");
        w.setStatus("APPROVED");
        w.setApplicationType("STEM_OPT");

        String str = w.toString();
        assertThat(str).contains("42");
        assertThat(str).contains("emp-042");
        assertThat(str).contains("APPROVED");
    }

    @Test
    void applicationWorkFlow_nullComment_isAllowed() {
        ApplicationWorkFlow w = new ApplicationWorkFlow();
        w.setComment(null);

        assertThat(w.getComment()).isNull();
    }

    // -----------------------------------------------------------------------
    // RegistrationToken — builder / setters / getters
    // -----------------------------------------------------------------------

    @Test
    void registrationToken_builderCreatesCorrectObject() {
        LocalDateTime expiry = LocalDateTime.of(2026, 5, 27, 3, 0);

        RegistrationToken token = RegistrationToken.builder()
                .token("abc-token-xyz")
                .email("new.hire@example.com")
                .expirationDate(expiry)
                .createBy(1)
                .build();

        assertThat(token.getToken()).isEqualTo("abc-token-xyz");
        assertThat(token.getEmail()).isEqualTo("new.hire@example.com");
        assertThat(token.getExpirationDate()).isEqualTo(expiry);
        assertThat(token.getCreateBy()).isEqualTo(1);
        assertThat(token.getId()).isNull();
    }

    @Test
    void registrationToken_settersAndGetters() {
        LocalDateTime expiry = LocalDateTime.of(2026, 5, 27, 3, 0);

        RegistrationToken token = new RegistrationToken();
        token.setId(10);
        token.setToken("my-token");
        token.setEmail("hr.test@example.com");
        token.setExpirationDate(expiry);
        token.setCreateBy(5);

        assertThat(token.getId()).isEqualTo(10);
        assertThat(token.getToken()).isEqualTo("my-token");
        assertThat(token.getEmail()).isEqualTo("hr.test@example.com");
        assertThat(token.getExpirationDate()).isEqualTo(expiry);
        assertThat(token.getCreateBy()).isEqualTo(5);
    }

    @Test
    void registrationToken_equalsAndHashCode_sameFields() {
        LocalDateTime expiry = LocalDateTime.of(2026, 5, 27, 3, 0);

        RegistrationToken t1 = new RegistrationToken(1, "tok-1", "a@b.com", expiry, 1);
        RegistrationToken t2 = new RegistrationToken(1, "tok-1", "a@b.com", expiry, 1);

        assertThat(t1).isEqualTo(t2);
        assertThat(t1.hashCode()).isEqualTo(t2.hashCode());
    }

    @Test
    void registrationToken_notEqual_whenTokenDiffers() {
        LocalDateTime expiry = LocalDateTime.of(2026, 5, 27, 3, 0);

        RegistrationToken t1 = new RegistrationToken(1, "tok-AAA", "a@b.com", expiry, 1);
        RegistrationToken t2 = new RegistrationToken(1, "tok-BBB", "a@b.com", expiry, 1);

        assertThat(t1).isNotEqualTo(t2);
    }

    @Test
    void registrationToken_toString_containsTokenValue() {
        RegistrationToken token = RegistrationToken.builder()
                .id(3)
                .token("visible-token")
                .email("user@example.com")
                .build();

        String str = token.toString();
        assertThat(str).contains("visible-token");
        assertThat(str).contains("user@example.com");
    }
}
