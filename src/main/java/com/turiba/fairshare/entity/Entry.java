package com.turiba.fairshare.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One ledger row. EntryType = MONEY or TIME.
 * For MONEY: amountEur is the receipt amount; hours is null.
 * For TIME : hours is the time spent; amountEur is computed in BalanceService
 *            by multiplying hours by the household's hourlyRateEur.
 */
@Entity
@Table(name = "entry")
public class Entry {

    public enum Type { MONEY, TIME }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private Type type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id")
    private Household household;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(name = "amount_eur")
    private BigDecimal amountEur;

    @Column(name = "hours")
    private BigDecimal hours;

    @Column(nullable = false)
    private LocalDate entryDate;

    @Column(length = 32)
    private String category;

    @Column(length = 200)
    private String note;

    public Long getId() { return id; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public Household getHousehold() { return household; }
    public void setHousehold(Household h) { this.household = h; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public BigDecimal getAmountEur() { return amountEur; }
    public void setAmountEur(BigDecimal amountEur) { this.amountEur = amountEur; }
    public BigDecimal getHours() { return hours; }
    public void setHours(BigDecimal hours) { this.hours = hours; }
    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
