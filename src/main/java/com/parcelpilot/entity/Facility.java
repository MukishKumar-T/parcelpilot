package com.parcelpilot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "facilities")
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** DD TT PPPPPP: district, taluk, pincode. */
    @Column(nullable = false, unique = true, length = 10)
    private String facilityNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FacilityType facilityType;

    /** Postal -> SubHub -> Hub. Null for a Hub. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Facility parent;

    @Column(nullable = false)
    private String name;
    @Column(length = 500)
    private String address;
    @Column(length = 6)
    private String pincode;
    private String email;
    @Column(length = 15)
    private String phone;
}