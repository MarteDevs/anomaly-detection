package com.iotmonitor.soap.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity @Data @Table(name = "devices")
public class Device {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String name;
    private String city;
    private Double latitude;
    private Double longitude;
    private String type;
    private LocalDateTime registeredAt;
}
