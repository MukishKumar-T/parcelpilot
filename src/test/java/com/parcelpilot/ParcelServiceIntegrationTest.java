package com.parcelpilot;

import com.parcelpilot.entity.*;
import com.parcelpilot.repository.*;
import com.parcelpilot.service.ParcelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ParcelServiceIntegrationTest {

    @Autowired ParcelService parcelService;
    @Autowired SenderRepository senderRepository;
    @Autowired CustomerRepository customerRepository;

    @Test
    void bookParcelCreatesTrackingNumberAndBookedStatus() {
        Sender sender = new Sender();
        sender.setCompanyName("Flipkart");
        sender.setContactEmail("support@flipkart.com");
        sender = senderRepository.save(sender);

        Customer customer = new Customer();
        customer.setName("Test User");
        customer.setPhone("9000000003");
        customer.setAddress("Chennai");
        customer = customerRepository.save(customer);

        Parcel parcel = parcelService.bookParcel(sender.getId(), customer.getId(), 2.5, "Chennai");

        assertTrue(parcel.getTrackingNumber().startsWith("PP"));
        assertEquals(ParcelStatus.BOOKED, parcel.getStatus());
    }
}