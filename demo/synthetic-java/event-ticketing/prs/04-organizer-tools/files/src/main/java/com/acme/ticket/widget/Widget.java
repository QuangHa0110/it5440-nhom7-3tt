package com.acme.ticket.widget;

import java.util.Map;

public interface Widget {

    String template();

    Map<String, Object> model(long eventId);
}
