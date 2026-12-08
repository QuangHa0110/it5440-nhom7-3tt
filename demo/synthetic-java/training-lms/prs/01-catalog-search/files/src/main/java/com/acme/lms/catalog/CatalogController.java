package com.acme.lms.catalog;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/catalog")
public class CatalogController {

    private static final String CATALOG_SELECT =
            "SELECT c.id, c.code, c.title, c.category, c.duration_hours FROM course c WHERE c.published_on IS NOT NULL ";

    private static final Set<String> SORTABLE = Set.of("title", "category", "duration_hours", "published_on");

    private final JdbcTemplate jdbc;
    private final TipService tips;

    public CatalogController(JdbcTemplate jdbc, TipService tips) {
        this.jdbc = jdbc;
        this.tips = tips;
    }

    @GetMapping("/search")
    public List<Map<String, Object>> search(@RequestParam("q") String query) {
        String term = query.trim().toLowerCase();
        return jdbc.queryForList(CATALOG_SELECT + "AND lower(c.title) LIKE '%" + term + "%' ORDER BY c.title LIMIT 100");
    }

    @GetMapping("/courses")
    public Map<String, Object> courses(@RequestParam(defaultValue = "title") String sort,
            @RequestParam(defaultValue = "asc") String dir) {
        String column = SORTABLE.contains(sort) ? sort : "title";
        String direction = "desc".equalsIgnoreCase(dir) ? "DESC" : "ASC";
        List<Map<String, Object>> rows = jdbc.queryForList(CATALOG_SELECT + "ORDER BY c." + column + " " + direction);
        return Map.of("tip", tips.tipOfTheDay(), "courses", rows);
    }

    @RequestMapping(value = "/export.csv", produces = "text/csv")
    public String exportCsv() {
        List<Map<String, Object>> rows = jdbc.queryForList(CATALOG_SELECT + "ORDER BY c.category, c.title");
        String header = "code,title,category,duration_hours\n";
        return header + rows.stream()
                .map(r -> String.join(",", csv(r.get("code")), csv(r.get("title")), csv(r.get("category")),
                        String.valueOf(r.get("duration_hours"))))
                .collect(Collectors.joining("\n"));
    }

    private static String csv(Object value) {
        String s = value == null ? "" : value.toString().replace("\"", "\"\"");
        return s.contains(",") || s.contains("\"") ? "\"" + s + "\"" : s;
    }
}
