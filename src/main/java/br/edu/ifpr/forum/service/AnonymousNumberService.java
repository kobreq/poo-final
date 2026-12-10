package br.edu.ifpr.forum.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class AnonymousNumberService {

    private static final String SESSION_NUMBER = "anonymousNumber";

    public int getNumber(HttpSession session) {
        Integer number = (Integer) session.getAttribute(SESSION_NUMBER);
        if (number == null) {
            number = ThreadLocalRandom.current().nextInt(100, 1000);
            session.setAttribute(SESSION_NUMBER, number);
        }
        return number;
    }
}
    