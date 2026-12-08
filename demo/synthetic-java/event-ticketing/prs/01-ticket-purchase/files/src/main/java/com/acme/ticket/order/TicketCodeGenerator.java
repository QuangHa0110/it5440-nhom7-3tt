package com.acme.ticket.order;

import java.util.Random;

public class TicketCodeGenerator {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 10;

    public String next() {
        StringBuilder code = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            code.append(ALPHABET.charAt(new Random().nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}
