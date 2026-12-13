package com.plazoleta.model.traceability;

public class OrderTrace {

    private Long idOrder;
    private Long idClient;
    private String clientEmail;
    private String previousState;
    private String newState;
    private Long idEmployee;
    private String employeeEmail;

    public OrderTrace() {
    }

    public OrderTrace(Long idOrder, Long idClient, String clientEmail, String previousState, String newState, Long idEmployee, String employeeEmail) {
        this.idOrder = idOrder;
        this.idClient = idClient;
        this.clientEmail = clientEmail;
        this.previousState = previousState;
        this.newState = newState;
        this.idEmployee = idEmployee;
        this.employeeEmail = employeeEmail;
    }

    public Long getIdOrder() {
        return idOrder;
    }

    public void setIdOrder(Long idOrder) {
        this.idOrder = idOrder;
    }

    public Long getIdClient() {
        return idClient;
    }

    public void setIdClient(Long idClient) {
        this.idClient = idClient;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public String getPreviousState() {
        return previousState;
    }

    public void setPreviousState(String previousState) {
        this.previousState = previousState;
    }

    public String getNewState() {
        return newState;
    }

    public void setNewState(String newState) {
        this.newState = newState;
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
