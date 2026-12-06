package com.example.salescompass.entity;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class CallRecordValidationTest {
    @Test
    void missingFieldsAreRejected() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertEquals(4, factory.getValidator().validate(new CallRecord()).size());
        }
    }

    @Test
    void negativeCountsAreRejectedAndZeroIsAccepted() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            CallRecord record = new CallRecord();
            record.setActivityDate(LocalDate.of(2026, 12, 1));
            record.setCallCount(-1);
            record.setPresidentTalkCount(-1);
            record.setAppointmentCount(-1);
            assertEquals(3, validator.validate(record).size());
            record.setCallCount(0);
            record.setPresidentTalkCount(0);
            record.setAppointmentCount(0);
            assertTrue(validator.validate(record).isEmpty());
        }
    }
}
