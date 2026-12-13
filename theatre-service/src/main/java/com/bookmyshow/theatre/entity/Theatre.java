
package com.bookmyshow.theatre.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "theatres")
@Getter
@Setter
public class Theatre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // One Theatre can have multiple Screens
    @OneToMany(
            mappedBy = "theatre",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
            /*
            For this project, I recommend not using CascadeType.REMOVE or CascadeType.
            ALL because deleting a theatre should not accidentally delete all its screens.
            We will also use soft deletion for screens and theatres.
            */
    )
    private List<Screen> screens = new ArrayList<>();

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (status == null) {
            status = "ACTIVE";
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Theatre() {
    }
}