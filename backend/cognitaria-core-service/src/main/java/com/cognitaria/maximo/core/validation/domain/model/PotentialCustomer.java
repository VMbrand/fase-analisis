package com.cognitaria.maximo.core.validation.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_potential_customers", indexes = {
    @Index(name = "idx_potential_customers_status", columnList = "status"),
    @Index(name = "idx_potential_customers_created_at", columnList = "created_at")
})
public class PotentialCustomer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(length = 120)
    private String contactName;

    @Column(length = 180)
    private String email;

    @Column(length = 80)
    private String phone;

    @Column(length = 120)
    private String segment;

    @Column(length = 120)
    private String city;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PotentialCustomer() {
    }

    public PotentialCustomer(String name, String contactName, String email, String phone, String segment, String city) {
        this(name, contactName, email, phone, segment, city, null);
    }

    public PotentialCustomer(String name, String contactName, String email, String phone, String segment, String city, String notes) {
        this.name = name;
        this.contactName = contactName;
        this.email = email;
        this.phone = phone;
        this.segment = segment;
        this.city = city;
        this.notes = notes;
        this.status = "DISCOVERY";
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getContactName() { return contactName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getSegment() { return segment; }
    public String getCity() { return city; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
}
