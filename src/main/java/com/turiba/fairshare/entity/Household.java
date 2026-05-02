package com.turiba.fairshare.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * A household is a flat shared by 2-3 users.
 * The hourlyRate is the per-household rate used to convert TimeEntry.hours -> EUR.
 * The inviteCode is a 5-character string used by other users to join (M2).
 */
@Entity
@Table(name = "household")
public class Household {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "hourly_rate_eur", nullable = false)
    private BigDecimal hourlyRateEur = new BigDecimal("8.00");

    @Column(name = "invite_code", nullable = false, unique = true, length = 8)
    private String inviteCode;

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getHourlyRateEur() { return hourlyRateEur; }
    public void setHourlyRateEur(BigDecimal r) { this.hourlyRateEur = r; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
}
