
package com.example.salescompass.entity;

import java.time.YearMonth;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Converter;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "monthly_reports",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"user_id", "target_month"}
    )
)
public class MonthlyReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "target_month", nullable = false, length = 7)
    @Convert(converter = YearMonthConverter.class)
    private YearMonth targetMonth;

    @Column(name = "good_points", columnDefinition = "TEXT")
    private String goodPoints;

    @Column(name = "challenges", columnDefinition = "TEXT")
    private String challenges;

    @Column(name = "next_month_goals", columnDefinition = "TEXT")
    private String nextMonthGoals;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Long getId() {
        return id;
    }

    public YearMonth getTargetMonth() {
        return targetMonth;
    }

    public void setTargetMonth(YearMonth targetMonth) {
        this.targetMonth = targetMonth;
    }

    public String getGoodPoints() {
        return goodPoints;
    }

    public void setGoodPoints(String goodPoints) {
        this.goodPoints = goodPoints;
    }

    public String getChallenges() {
        return challenges;
    }

    public void setChallenges(String challenges) {
        this.challenges = challenges;
    }

    public String getNextMonthGoals() {
        return nextMonthGoals;
    }

    public void setNextMonthGoals(String nextMonthGoals) {
        this.nextMonthGoals = nextMonthGoals;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Converter
    public static class YearMonthConverter
            implements AttributeConverter<YearMonth, String> {

        @Override
        public String convertToDatabaseColumn(YearMonth value) {
            return value == null ? null : value.toString();
        }

        @Override
        public YearMonth convertToEntityAttribute(String value) {
            return value == null ? null : YearMonth.parse(value);
        }
    }
}
