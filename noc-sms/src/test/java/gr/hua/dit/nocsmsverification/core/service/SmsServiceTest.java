package gr.hua.dit.nocsmsverification.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import gr.hua.dit.nocsmsverification.core.dto.VerifyOtpResponse;

class SmsServiceTest {

    private static final String PHONE = "+306912345678";

    private SmsService smsService;

    @BeforeEach
    void setUp() {
        smsService = new SmsService();
    }

    @SuppressWarnings("unchecked")
    private String storedCode(String phone) {
        Map<String, String> codes = (Map<String, String>) ReflectionTestUtils.getField(smsService, "codes");
        assertNotNull(codes);
        return codes.get(phone);
    }

    @Test
    void verifyFailsWhenNoCodeWasSent() {
        VerifyOtpResponse response = smsService.verifyOtp(PHONE, "123456");

        assertFalse(response.success());
    }

    @Test
    void verifyFailsWithWrongCode() {
        smsService.sendOtp(PHONE);

        // Letters can never match a generated numeric code.
        VerifyOtpResponse response = smsService.verifyOtp(PHONE, "abcdef");

        assertFalse(response.success());
        assertEquals("Invalid verification code.", response.message());
    }

    @Test
    void verifySucceedsWithCorrectCode() {
        smsService.sendOtp(PHONE);
        String code = storedCode(PHONE);

        VerifyOtpResponse response = smsService.verifyOtp(PHONE, code);

        assertTrue(response.success());
    }

    @Test
    void codeCanOnlyBeUsedOnce() {
        smsService.sendOtp(PHONE);
        String code = storedCode(PHONE);

        assertTrue(smsService.verifyOtp(PHONE, code).success());
        assertFalse(smsService.verifyOtp(PHONE, code).success());
    }
}
