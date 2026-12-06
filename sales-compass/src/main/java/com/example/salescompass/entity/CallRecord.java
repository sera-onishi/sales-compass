
package com.example.salescompass.entity;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "call_record", indexes = {
    @Index(name = "idx_user_activity", columnList = "user_id, activity_date")
})
public class CallRecord {

    // 主キー・IDの自動生成
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ユーザーとの紐づけ
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // 活動日
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @NotNull(message = "活動日を入力してください")
    private LocalDate activityDate;

    // 架電件数
    @NotNull(message = "架電件数を入力してください")
    @Min(value = 0, message = "架電件数は0以上で入力してください")
    private Integer callCount;

    // 社長対話件数
    @NotNull(message = "社長対話件数を入力してください")
    @Min(value = 0, message = "社長対話件数は0以上で入力してください")
    private Integer presidentTalkCount;

    // アポイント件数
    @NotNull(message = "アポイント件数を入力してください")
    @Min(value = 0, message = "アポイント件数は0以上で入力してください")
    private Integer appointmentCount;

    public void setActivityDate(LocalDate activityDate) {
        this.activityDate = activityDate;
    }

    public void setCallCount(Integer callCount) {
        this.callCount = callCount;
    }

    public void setPresidentTalkCount(Integer presidentTalkCount) {
        this.presidentTalkCount = presidentTalkCount;
    }

    public void setAppointmentCount(Integer appointmentCount) {
        this.appointmentCount = appointmentCount;
    }

    public LocalDate getActivityDate() {
        return activityDate;
    }

    public Integer getCallCount() {
        return callCount;
    }

    public Integer getPresidentTalkCount() {
        return presidentTalkCount;
    }

    public Integer getAppointmentCount() {
        return appointmentCount;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
