package com.example.ticketpulse.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

@Entity
@Table ( name = "reservation" )
@Getter
@Setter
public class Reservation {

    @EmbeddedId
    private ReservationID id;

    @Column ( nullable = false )
    private Integer tickets;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column ( nullable = false)
    private PaymentStatus status;

    @Column(name = "stripe_id")
    private String stripeId;

    @ManyToOne ( fetch = FetchType.LAZY )
    @MapsId ( "ide" )
    @JoinColumn ( name = "ide" )
    private Event event;

    @ManyToOne ( fetch = FetchType.LAZY )
    @MapsId ( "idu" )
    @JoinColumn ( name = "idu" )
    private Users users;

    public Reservation(){}

    public Reservation(ReservationID id, Integer tickets, PaymentStatus status){
        this.id = id;
        this.tickets = tickets;
        this.status = status;
    }

    public Reservation(Event e, Users u, Integer tickets, PaymentStatus status){
        this.event = e;
        this.users = u;
        this.id = new ReservationID(e.getId(),u.getId());
        this.tickets = tickets;
        this.status = status;
    }
}
