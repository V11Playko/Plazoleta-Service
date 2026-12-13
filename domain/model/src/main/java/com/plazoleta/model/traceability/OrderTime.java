package com.plazoleta.model.traceability;

public class OrderTime {

    private Long idOrder;
    private Long durationSeconds;
    private Long idEmployee;
    private String employeeEmail;

    public OrderTime() {
    }

    public OrderTime(Long idOrder, Long durationSeconds, Long idEmployee, String employeeEmail) {
        this.idOrder = idOrder;
        this.durationSeconds = durationSeconds;
        this.idEmployee = idEmployee;
        this.employeeEmail = employeeEmail;
    }

    public Long getIdOrder() {
        return idOrder;
    }

    public void setIdOrder(Long idOrder) {
        this.idOrder = idOrder;
    }

    public Long getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Long getIdEmployee() {
        return idEmployee;
    }

    public void setIdEmployee(Long idEmployee) {
        this.idEmployee = idEmployee;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public void setEmployeeEmail(String employeeEmail) {
        this.employeeEmail = employeeEmail;
    }
}
