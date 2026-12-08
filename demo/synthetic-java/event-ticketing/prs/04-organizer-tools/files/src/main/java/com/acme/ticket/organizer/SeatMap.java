package com.acme.ticket.organizer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SeatMap implements Serializable {

    private static final long serialVersionUID = 3L;

    public record Section(String name, int rows, int seatsPerRow, String priceTier) implements Serializable {
    }

    private String venue;
    private final List<Section> sections = new ArrayList<>();

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public List<Section> getSections() { return sections; }

    public int capacity() {
        return sections.stream().mapToInt(s -> s.rows() * s.seatsPerRow()).sum();
    }
}
