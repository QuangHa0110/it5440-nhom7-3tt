package com.acme.ticket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Event {

    private long id;
    private String slug;
    private String title;
    private String venue;
    private LocalDateTime startsAt;
    private int capacity;
    private int sold;
    private BigDecimal price;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getSold() { return sold; }
    public void setSold(int sold) { this.sold = sold; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int remaining() {
        return Math.max(capacity - sold, 0);
    }
}
