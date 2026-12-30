package com.parcelpilot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "parcels")
public class Parcel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String trackingNo;

    @Column(nullable = false)
    private String senderName;
    @Column(nullable = false, length = 15)
    private String senderPhone;
    @Column(nullable = false, length = 500)
    private String senderAddress;
    @Column(nullable = false, length = 6)
    private String senderPincode;

    @Column(nullable = false)
    private String receiverName;
    @Column(nullable = false, length = 15)
    private String receiverPhone;
    @Column(nullable = false, length = 500)
    private String receiverAddress;
    @Column(nullable = false, length = 6)
    private String receiverPincode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_facility_id")
    private Facility currentFacility;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ParcelStatus currentStatus = ParcelStatus.BOOKED;

    private String deliveryOtpHash;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}