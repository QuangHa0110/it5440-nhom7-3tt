package com.acme.lms.course;

import com.acme.lms.model.Course;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CourseRepository {

    static final String COURSE_COLUMNS =
            "SELECT c.id, c.code, c.title, c.category, u.full_name, c.duration_hours, c.published_on "
                    + "FROM course c JOIN app_user u ON u.id = c.instructor_id ";

    private final JdbcTemplate jdbc;

    public CourseRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Course> published() {
        return jdbc.query(COURSE_COLUMNS + "WHERE c.published_on IS NOT NULL ORDER BY c.title", CourseRepository::map);
    }

    public Optional<Course> findById(long id) {
        return jdbc.query(COURSE_COLUMNS + "WHERE c.id = ?", CourseRepository::map, id).stream().findFirst();
    }

    public boolean isEnrolled(long courseId, long learnerId) {
        Integer n = jdbc.queryForObject(
                "SELECT count(*) FROM enrollment WHERE course_id = ? AND learner_id = ?", Integer.class, courseId,
                learnerId);
        return n != null && n > 0;
    }

    static Course map(ResultSet rs, int row) throws SQLException {
        return new Course(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getInt(6), rs.getDate(7) == null ? null : rs.getDate(7).toLocalDate());
    }
}
