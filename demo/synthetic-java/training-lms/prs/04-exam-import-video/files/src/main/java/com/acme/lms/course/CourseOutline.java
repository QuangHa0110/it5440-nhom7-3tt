package com.acme.lms.course;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CourseOutline implements Serializable {

    private static final long serialVersionUID = 3L;

    private String title;
    private final List<String> modules = new ArrayList<>();
    private final List<String> resources = new ArrayList<>();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<String> getModules() { return modules; }
    public List<String> getResources() { return resources; }
}
