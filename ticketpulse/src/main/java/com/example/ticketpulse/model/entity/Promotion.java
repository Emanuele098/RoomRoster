package com.example.ticketpulse.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table( name = "promotion_request")
@Getter
@Setter
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idu", nullable = false)
    private Users user;

    @Column( name = "organization_name",nullable = false, length = 100)
    private String organizationName;

    @Column(nullable = false)
    private String motivation;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(nullable = false)
    private PromotionStatus status;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false,unique = true, length = 36)
    private String token;

    public Promotion(){}

    public Promotion(Users user, String organizationName, String motivation) {
        this.user = user;
        this.organizationName = organizationName;
        this.motivation = motivation;
        this.status = PromotionStatus.pending;
        this.date = LocalDateTime.now();
        this.token = UUID.randomUUID().toString();
    }
}
