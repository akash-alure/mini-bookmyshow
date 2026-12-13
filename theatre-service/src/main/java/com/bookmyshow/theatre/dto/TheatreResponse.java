
package com.bookmyshow.theatre.dto;

import java.time.LocalDateTime;

public class TheatreResponse {

    private Long id;
    private String name;
    private String city;
    private String address;
    private String status;
    private LocalDateTime createdAt;

    public TheatreResponse() {
    }

    public TheatreResponse(
            Long id,
            String name,
            String city,
            String address,
            String status,
            LocalDateTime createdAt) {

        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}