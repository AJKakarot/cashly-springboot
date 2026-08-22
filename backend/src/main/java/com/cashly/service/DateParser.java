package com.cashly.service;

import com.cashly.exception.BadRequestException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

public final class DateParser {

    private DateParser() {
    }

    public static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Date is required");
        }
        try {
            if (value.contains("T")) {
                return Instant.parse(value).atZone(ZoneOffset.UTC).toLocalDate();
            }
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Invalid date format: " + value);
        }
    }

    public static LocalDate parseOptionalDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return parseDate(value);
    }
}
