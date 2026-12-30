package com.parcelpilot.service;

import com.parcelpilot.dto.Dtos.*;
import com.parcelpilot.entity.*;
import com.parcelpilot.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
@Transactional
public class FacilityService {
    private final FacilityRepository facilities;

    public FacilityView create(CreateFacility r) {
        Facility parent = null;
        if (r.type() != FacilityType.HUB) {
            FacilityType expected = r.type() == FacilityType.POSTAL ? FacilityType.SUB_HUB : FacilityType.HUB;
            if (r.parentId() == null) throw new ResponseStatusException(BAD_REQUEST, "parentId is required");
            parent = facilities.findById(r.parentId())
                    .filter(p -> p.getFacilityType() == expected)
                    .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Parent must be a " + expected));
        }
        String no = facilityNo(r);
        if (parent != null) {
            int prefix = r.type() == FacilityType.POSTAL ? 4 : 2;
            if (!parent.getFacilityNo().regionMatches(0, no, 0, prefix))
                throw new ResponseStatusException(BAD_REQUEST, "Parent is in another district or taluk");
        }
        if (facilities.existsByFacilityNo(no)) throw new ResponseStatusException(CONFLICT, "Facility exists");

        Facility f = new Facility();
        f.setFacilityNo(no);
        f.setFacilityType(r.type());
        f.setParent(parent);
        f.setName(r.name());
        f.setAddress(r.address());
        f.setPincode(r.pincode());
        f.setEmail(r.email());
        f.setPhone(r.phone());
        return FacilityView.of(facilities.save(f));
    }

    private String facilityNo(CreateFacility r) {
        if (r.type() == FacilityType.HUB) return "%02d00000000".formatted(r.districtNo());
        if (r.talukNo() == 0) throw new ResponseStatusException(BAD_REQUEST, "talukNo is required");
        if (r.type() == FacilityType.SUB_HUB) return "%02d%02d000000".formatted(r.districtNo(), r.talukNo());
        if (r.pincode() == null) throw new ResponseStatusException(BAD_REQUEST, "pincode is required");
        return "%02d%02d%s".formatted(r.districtNo(), r.talukNo(), r.pincode());
    }
}