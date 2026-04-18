package com.cosmicdeflation.cryptogenerator.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;


@Getter
@Setter
@EqualsAndHashCode
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "USER")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true, nullable = false)
    private Integer id;

    @Column(name = "USERNAME", unique = true, nullable = false)
    private String username;

    @Column(name = "FIRSTNAME", nullable = false)
    private String firstname;

    @Column(name = "LASTNAME", nullable = false)
    private String lastname;

    @Column(name = "EMAIL", nullable = false)
    private String email;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "user")
    private List<TradingStrategy> strategies;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "user")
    private List<Subscription> subscriptions;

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
