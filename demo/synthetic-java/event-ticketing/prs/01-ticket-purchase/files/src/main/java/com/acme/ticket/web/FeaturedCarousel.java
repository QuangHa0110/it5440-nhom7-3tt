package com.acme.ticket.web;

import com.acme.ticket.model.Event;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class FeaturedCarousel {

    private FeaturedCarousel() {
    }

    static List<Event> rotate(List<Event> featured) {
        if (featured.size() < 2) {
            return featured;
        }
        int offset = new Random().nextInt(featured.size());
        List<Event> out = new ArrayList<>(featured.size());
        for (int i = 0; i < featured.size(); i++) {
            out.add(featured.get((offset + i) % featured.size()));
        }
        return out;
    }
}
