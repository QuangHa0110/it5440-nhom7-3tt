package com.acme.ticket.widget;

import java.util.Map;

public class CountdownWidget implements Widget {

    @Override
    public String template() {
        return "/WEB-INF/widgets/countdown.jsp";
    }

    @Override
    public Map<String, Object> model(long eventId) {
        return Map.of("eventId", eventId);
    }
}
