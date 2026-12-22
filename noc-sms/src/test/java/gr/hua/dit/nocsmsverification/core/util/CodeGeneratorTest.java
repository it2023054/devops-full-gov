package gr.hua.dit.nocsmsverification.core.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CodeGeneratorTest {

    @Test
    void generatesSixDigitNumericCode() {
        for (int i = 0; i < 1000; i++) {
            String code = CodeGenerator.generate6DigitCode();
            assertEquals(6, code.length());
            assertTrue(code.matches("\\d{6}"), "Code must contain only digits: " + code);
        }
    }
}
