package com.acme.ticket.organizer;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;

public class SeatMapStore {

    public SeatMap readUploadedTemplate(InputStream upload) throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(upload)) {
            return (SeatMap) in.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("File sơ đồ chỗ ngồi không đúng định dạng", e);
        }
    }

    public SeatMap defaultLayout(String venueCode) throws IOException {
        String resource = "/seatmaps/" + ("HALL-B".equals(venueCode) ? "hall-b" : "hall-a") + ".bin";
        try (InputStream bundled = SeatMapStore.class.getResourceAsStream(resource);
                ObjectInputStream in = new ObjectInputStream(bundled)) {
            return (SeatMap) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Sơ đồ mặc định đóng gói bị hỏng", e);
        }
    }
}
