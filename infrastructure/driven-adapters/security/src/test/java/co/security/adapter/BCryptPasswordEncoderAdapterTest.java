package co.security.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BCryptPasswordEncoderAdapterTest {

    @Test
    void encodesAndChecksPasswordsUsingBcrypt() {
        BCryptPasswordEncoderAdapter adapter = new BCryptPasswordEncoderAdapter(new BCryptPasswordEncoder(4));

        String encodedPassword = adapter.encode("CorrectPass1!");

        assertNotEquals("CorrectPass1!", encodedPassword);
        assertTrue(adapter.matches("CorrectPass1!", encodedPassword));
        assertFalse(adapter.matches("WrongPass1!", encodedPassword));
    }
}
