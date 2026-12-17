package com.habitstep.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="push_device")
public class PushDevice {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false,unique=true,length=1500)
    public String endpoint;
    public Integer userId;
    public String p256dh;
    public String auth;
    public LocalDate lastSent;
}
