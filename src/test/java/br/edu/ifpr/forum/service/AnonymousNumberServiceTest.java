package br.edu.ifpr.forum.service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnonymousNumberServiceTest {

    private final AnonymousNumberService service = new AnonymousNumberService();

    @Test
    void keepsTheSameNumberInOneSession() {
        MockHttpSession session = new MockHttpSession();

        int firstNumber = service.getNumber(session);
        int nextNumber = service.getNumber(session);

        assertEquals(firstNumber, nextNumber);
        assertTrue(firstNumber >= 100 && firstNumber <= 999);
    }

    @Test
    void assignsANumberToEachSession() {
        MockHttpSession firstSession = new MockHttpSession();
        MockHttpSession secondSession = new MockHttpSession();

        int firstNumber = service.getNumber(firstSession);
        int secondNumber = service.getNumber(secondSession);

        assertTrue(firstNumber >= 100 && firstNumber <= 999);
        assertTrue(secondNumber >= 100 && secondNumber <= 999);
        assertTrue(firstSession.getAttribute("anonymousNumber") != null);
        assertTrue(secondSession.getAttribute("anonymousNumber") != null);
    }
}
