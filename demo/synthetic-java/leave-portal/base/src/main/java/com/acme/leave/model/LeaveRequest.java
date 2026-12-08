package com.acme.leave.model;

import java.time.LocalDate;

public class LeaveRequest {

    public enum Status { PENDING, APPROVED, REJECTED, CANCELLED }

    private long id;
    private long employeeId;
    private String employeeName;
    private String department;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private Status status;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getEmployeeId() { return employeeId; }
    public void setEmployeeId(long employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public int days() {
        return (int) (endDate.toEpochDay() - startDate.toEpochDay()) + 1;
    }
}
