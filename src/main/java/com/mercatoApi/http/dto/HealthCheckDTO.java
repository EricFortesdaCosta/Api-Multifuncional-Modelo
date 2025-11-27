package com.mercatoApi.http.dto;

public class HealthCheckDTO {
    public String env;
    public boolean dbOk;
    public boolean siteDbOk;
    public String message;

    public HealthCheckDTO(String env, boolean dbOk, boolean siteDbOk, String message) {
        this.env = env;
        this.dbOk = dbOk;
        this.siteDbOk = siteDbOk;
        this.message = message;
    }
}
