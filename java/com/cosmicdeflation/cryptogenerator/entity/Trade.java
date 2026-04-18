package com.cosmicdeflation.cryptogenerator.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Trade")
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true, nullable = false)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "OPEN_ORDER_ID")
    private Order openOrder;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CLOSE_ORDER_ID")
    private Order closeOrder;

    @Column(name = "ROW_DATE", nullable = false)
    private Date rowDate;

    @Column(name = "LAST_UPDATE", nullable = false)
    private Date lastUpdate;

    @PrePersist
    public void prePersist() {
        this.rowDate = this.lastUpdate = new Date();
    }

    @PreUpdate
    public void preUpdate() {
        this.lastUpdate = new Date();
    }
}
