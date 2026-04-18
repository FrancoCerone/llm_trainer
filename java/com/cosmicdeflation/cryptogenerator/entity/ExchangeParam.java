package com.cosmicdeflation.cryptogenerator.entity;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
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
@Table(name = "EXCHANGE_PARAM")
public class ExchangeParam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "EXCHANGE", nullable = false)
    private Exchange exchange;

    @Column(name = "DESCRIPTION", nullable = false)
    private String description;

    @Column(name = "KEY_NAME", nullable = false)
    private String key;

    @Column(name = "VALUE", nullable = false)
    private String value;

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
