package com.tomasmendez.picadito.club;

import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "opening_hours")
public class OpeningHours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long clubId;

    @Convert(converter = DayOfWeekConverter.class)
    @Column(nullable = false, updatable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private boolean closed;

    private LocalTime openTime;

    private LocalTime closeTime;

    protected OpeningHours() {
    }

    public OpeningHours(Long clubId, DayOfWeek dayOfWeek, boolean closed,
                        LocalTime openTime, LocalTime closeTime) {
        this.clubId = clubId;
        this.dayOfWeek = dayOfWeek;
        update(closed, openTime, closeTime);
    }

    public Long getId() { return id; }
    public Long getClubId() { return clubId; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public boolean isClosed() { return closed; }
    public LocalTime getOpenTime() { return openTime; }
    public LocalTime getCloseTime() { return closeTime; }

    public void update(boolean closed, LocalTime openTime, LocalTime closeTime) {
        if (closed) {
            if (openTime != null || closeTime != null) {
                throw new IllegalArgumentException("A closed day cannot have opening or closing times");
            }
        } else if (openTime == null || closeTime == null || !openTime.isBefore(closeTime)) {
            throw new IllegalArgumentException("An open day needs an opening time before its closing time");
        }
        this.closed = closed;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }
}
