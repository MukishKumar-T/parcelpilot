package com.parcelpilot.dto;

import com.parcelpilot.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;

public final class Dtos {
    private Dtos() {}

    public record Person(@NotBlank String name, @NotBlank @Pattern(regexp = "\\d{10}") String phone,
                         @NotBlank String address, @NotBlank @Pattern(regexp = "\\d{6}") String pincode) {}

    public record BookParcel(@NotNull @Valid Person sender, @NotNull @Valid Person receiver,
                             @NotNull Long facilityId, @NotNull Long employeeId) {}

    public record UpdateStatus(@NotNull ParcelStatus status, @NotNull Long facilityId,
                               @NotNull Long employeeId) {}

    public record Deliver(@NotNull Long employeeId, @NotBlank String otp) {}

    public record ParcelView(String trackingNo, ParcelStatus status, String currentFacility, Instant createdAt) {
        public static ParcelView of(Parcel p) {
            return new ParcelView(p.getTrackingNo(), p.getCurrentStatus(),
                    p.getCurrentFacility() == null ? null : p.getCurrentFacility().getName(),
                    p.getCreatedAt());
        }
    }

    public record EventView(ParcelStatus status, Instant eventTime, String facility, String handledBy) {
        public static EventView of(ParcelEvent e) {
            return new EventView(e.getStatus(), e.getEventTime(),
                    e.getFacility() == null ? null : e.getFacility().getName(),
                    e.getEmployee() == null ? null : e.getEmployee().getName());
        }
    }

    public record CreateFacility(@NotNull FacilityType type, @Min(1) @Max(99) int districtNo,
                                 @Min(0) @Max(99) int talukNo, @Pattern(regexp = "\\d{6}") String pincode,
                                 Long parentId, @NotBlank String name, String address,
                                 @Email String email, String phone) {}

    public record FacilityView(Long id, String facilityNo, FacilityType type, String name) {
        public static FacilityView of(Facility f) {
            return new FacilityView(f.getId(), f.getFacilityNo(), f.getFacilityType(), f.getName());
        }
    }

    public record CreateEmployee(@NotBlank String empNo, @NotBlank String name,
                                 @NotBlank @Size(min = 8, max = 72) String password,
                                 @NotBlank @Email String email, @NotBlank String phone,
                                 @NotNull Role role, @NotNull Long facilityId) {}

    public record EmployeeView(Long id, String empNo, String name, Role role) {
        public static EmployeeView of(Employee e) {
            return new EmployeeView(e.getId(), e.getEmpNo(), e.getName(), e.getRole());
        }
    }
}