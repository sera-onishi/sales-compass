package com.example.salescompass.entity;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;



@Entity //DBの1行をJavaで扱うクラスですという宣言
public class CallRecord {

    @Id //IDを発行するのはDB、このフィールドが主キーです
    @GeneratedValue(strategy = GenerationType.IDENTITY)//IDの自動生成を指定、番号の生成と割り当てをDBに任せる
    
    //フィールド情報「変数の型 変数名;」、フィールド名やアノテーションを使ってDBの列と対応付ける
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate activityDate;
    
    private Integer callCount;
    private Integer presidentTalkCount;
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
