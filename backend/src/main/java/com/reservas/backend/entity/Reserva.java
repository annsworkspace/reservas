package com.reservas.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many reservations → one recurso. Creates a "recurso_id" column (foreign key)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recurso_id", nullable = false)
    private Recurso recurso;

    @Column(nullable = false, length = 100)
    private String responsavel;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusReserva status = StatusReserva.ATIVA;

    protected Reserva() {}

    public Reserva(Recurso recurso, String responsavel, LocalDateTime inicio, LocalDateTime fim) {
        this.recurso = recurso;
        this.responsavel = responsavel;
        this.inicio = inicio;
        this.fim = fim;
    }

    public void cancelar() {
        this.status = StatusReserva.CANCELADA;
    }

    public Long getId() { return id; }
    public Recurso getRecurso() { return recurso; }
    public String getResponsavel() { return responsavel; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFim() { return fim; }
    public StatusReserva getStatus() { return status; }
}