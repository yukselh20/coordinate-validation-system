package com.hamza.lab4.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "results")
@Data
@NoArgsConstructor
public class Result implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double x;

    @Column(nullable = false)
    private Double y;

    @Column(nullable = false)
    private Double r;

    @Column(nullable = false)
    private boolean hit;

    @Column(nullable = false)
    private LocalDateTime checkTime;

    @Column(nullable = false)
    private long executionTime;

    @ManyToOne // many results to one user
    @JoinColumn(name = "user_id", nullable = false) // for foreign key userid in user. her usera özel resultlar var.
    private User user;

    public Result(Double x, Double y, Double r, boolean hit, LocalDateTime checkTime, long executionTime, User user) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.checkTime = checkTime;
        this.executionTime = executionTime;
        this.user = user;
    }
}
