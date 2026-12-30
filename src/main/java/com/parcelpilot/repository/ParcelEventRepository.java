package com.parcelpilot.repository;

import com.parcelpilot.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ParcelEventRepository extends JpaRepository<ParcelEvent, Long> {
    List<ParcelEvent> findByParcelIdOrderByEventTimeAsc(Long parcelId);
}