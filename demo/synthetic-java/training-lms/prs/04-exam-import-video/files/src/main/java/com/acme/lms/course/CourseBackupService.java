package com.acme.lms.course;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CourseBackupService {

    public byte[] backup(CourseOutline outline) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(outline);
        }
        return bytes.toByteArray();
    }

    public CourseOutline restore(MultipartFile backupFile) throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(backupFile.getInputStream())) {
            return (CourseOutline) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("File sao lưu không đúng định dạng", e);
        }
    }

    public CourseOutline duplicateForNewClass(CourseOutline source, String newTitle) throws IOException {
        byte[] snapshot = backup(source);
        try (ObjectInputStream copy = new ObjectInputStream(new ByteArrayInputStream(snapshot))) {
            CourseOutline outline = (CourseOutline) copy.readObject();
            outline.setTitle(newTitle);
            return outline;
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }
}
