package com.plazoleta.model.efficiency;

public class EmployeeRanking {

    private Long idEmployee;
    private String employeeEmail;
    private Long averageSeconds;
    private Integer orders;

    public EmployeeRanking() {
    }

    public EmployeeRanking(Long idEmployee, String employeeEmail, Long averageSeconds, Integer orders) {
        this.idEmployee = idEmployee;
        this.employeeEmail = employeeEmail;
        this.averageSeconds = averageSeconds;
        this.orders = orders;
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

    public Long getAverageSeconds() {
        return averageSeconds;
    }

    public void setAverageSeconds(Long averageSeconds) {
        this.averageSeconds = averageSeconds;
    }

    public Integer getOrders() {
        return orders;
    }

    public void setOrders(Integer orders) {
        this.orders = orders;
    }
}
