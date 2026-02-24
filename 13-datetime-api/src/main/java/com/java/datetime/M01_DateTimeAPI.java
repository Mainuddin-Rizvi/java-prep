package com.java.datetime;

import java.time.*;
import java.time.format.*;
import java.time.temporal.*;
import java.util.*;

/**
 * ============================================
 * DATE/TIME API (Java 8+) - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Why new API?
 *    - java.util.Date is mutable (thread-unsafe)
 *    - Months are 0-indexed (confusing)
 *    - Poor timezone handling
 *    - New API: immutable, thread-safe, clear
 * 
 * 2. Key Classes:
 *    - LocalDate: date without time (2023-01-15)
 *    - LocalTime: time without date (14:30:00)
 *    - LocalDateTime: date + time (2023-01-15T14:30)
 *    - ZonedDateTime: date + time + timezone
 *    - Instant: machine timestamp (UTC)
 *    - Period: date-based amount (years, months, days)
 *    - Duration: time-based amount (hours, minutes, seconds)
 * 
 * 3. All classes are IMMUTABLE
 *    - Methods return new objects
 *    - Safe for concurrent use
 */
public class M01_DateTimeAPI {

    public static void main(String[] args) {
        System.out.println("=== Date/Time API ===\n");

        localDateDemo();
        localTimeDemo();
        localDateTimeDemo();
        zonedDateTimeDemo();
        periodAndDurationDemo();
        formattingParsingDemo();
        temporalAdjustersDemo();
    }

    static void localDateDemo() {
        System.out.println("--- LocalDate ---");
        
        // Creating
        LocalDate today = LocalDate.now();
        LocalDate specific = LocalDate.of(2023, 12, 25);
        LocalDate parsed = LocalDate.parse("2023-06-15");
        
        System.out.println("Today: " + today);
        System.out.println("Christmas 2023: " + specific);
        System.out.println("Parsed: " + parsed);
        
        // Getting components
        System.out.println("Year: " + today.getYear());
        System.out.println("Month: " + today.getMonth() + " (" + today.getMonthValue() + ")");
        System.out.println("Day: " + today.getDayOfMonth());
        System.out.println("Day of week: " + today.getDayOfWeek());
        System.out.println("Day of year: " + today.getDayOfYear());
        System.out.println("Is leap year: " + today.isLeapYear());
        
        // Manipulation (returns NEW object!)
        LocalDate tomorrow = today.plusDays(1);
        LocalDate lastMonth = today.minusMonths(1);
        LocalDate nextYear = today.plus(1, ChronoUnit.YEARS);
        
        System.out.println("Tomorrow: " + tomorrow);
        System.out.println("Last month: " + lastMonth);
        
        // Comparison
        System.out.println("Is before Christmas? " + today.isBefore(specific));
        
        System.out.println();
    }

    static void localTimeDemo() {
        System.out.println("--- LocalTime ---");
        
        LocalTime now = LocalTime.now();
        LocalTime noon = LocalTime.NOON;
        LocalTime specific = LocalTime.of(14, 30, 0);
        LocalTime parsed = LocalTime.parse("09:15:30");
        
        System.out.println("Now: " + now);
        System.out.println("Noon: " + noon);
        System.out.println("Specific: " + specific);
        
        // Components
        System.out.println("Hour: " + now.getHour());
        System.out.println("Minute: " + now.getMinute());
        System.out.println("Second: " + now.getSecond());
        System.out.println("Nano: " + now.getNano());
        
        // Manipulation
        LocalTime later = now.plusHours(2).plusMinutes(30);
        System.out.println("2h 30m later: " + later);
        
        // Truncation
        LocalTime truncated = now.truncatedTo(ChronoUnit.MINUTES);
        System.out.println("Truncated to minutes: " + truncated);
        
        System.out.println();
    }

    static void localDateTimeDemo() {
        System.out.println("--- LocalDateTime ---");
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime specific = LocalDateTime.of(2023, 12, 25, 10, 30, 0);
        LocalDateTime combined = LocalDateTime.of(LocalDate.now(), LocalTime.NOON);
        
        System.out.println("Now: " + now);
        System.out.println("Christmas morning: " + specific);
        System.out.println("Today at noon: " + combined);
        
        // Extract date/time
        LocalDate date = now.toLocalDate();
        LocalTime time = now.toLocalTime();
        System.out.println("Date part: " + date);
        System.out.println("Time part: " + time);
        
        // With methods (change single field)
        LocalDateTime changedHour = now.withHour(12);
        LocalDateTime changedMonth = now.withMonth(1);
        System.out.println("Changed hour to 12: " + changedHour);
        
        System.out.println();
    }

    static void zonedDateTimeDemo() {
        System.out.println("--- ZonedDateTime & Instant ---");
        
        // Available zones
        Set<String> zones = ZoneId.getAvailableZoneIds();
        System.out.println("Total zones: " + zones.size());
        
        // Current zone
        ZoneId myZone = ZoneId.systemDefault();
        System.out.println("System zone: " + myZone);
        
        // ZonedDateTime
        ZonedDateTime nowHere = ZonedDateTime.now();
        ZonedDateTime nowTokyo = ZonedDateTime.now(ZoneId.of("Asia/Tokyo"));
        ZonedDateTime nowNY = ZonedDateTime.now(ZoneId.of("America/New_York"));
        
        System.out.println("Now (local): " + nowHere);
        System.out.println("Now (Tokyo): " + nowTokyo);
        System.out.println("Now (New York): " + nowNY);
        
        // Convert between zones
        ZonedDateTime converted = nowHere.withZoneSameInstant(ZoneId.of("UTC"));
        System.out.println("Same instant in UTC: " + converted);
        
        // Instant - machine timestamp (UTC)
        Instant instant = Instant.now();
        System.out.println("Instant: " + instant);
        System.out.println("Epoch seconds: " + instant.getEpochSecond());
        
        // Convert between Instant and ZonedDateTime
        ZonedDateTime fromInstant = instant.atZone(ZoneId.of("Europe/London"));
        Instant toInstant = nowHere.toInstant();
        System.out.println("Instant to ZonedDateTime: " + fromInstant);
        
        // OffsetDateTime (fixed offset, no DST handling)
        OffsetDateTime offsetDT = OffsetDateTime.now(ZoneOffset.ofHours(5));
        System.out.println("Offset +5: " + offsetDT);
        
        System.out.println();
    }

    static void periodAndDurationDemo() {
        System.out.println("--- Period & Duration ---");
        
        // Period - date-based (years, months, days)
        Period threeMonths = Period.ofMonths(3);
        Period twoYears = Period.ofYears(2);
        Period complex = Period.of(1, 2, 15); // 1 year, 2 months, 15 days
        
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 4, 15);
        Period between = Period.between(start, end);
        
        System.out.println("Period: " + between);
        System.out.println("3 months from now: " + LocalDate.now().plus(threeMonths));
        
        // Duration - time-based (hours, minutes, seconds)
        Duration twoHours = Duration.ofHours(2);
        Duration fromMinutes = Duration.ofMinutes(90);
        Duration complex2 = Duration.ofHours(2).plusMinutes(30);
        
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(14, 30);
        Duration durationBetween = Duration.between(startTime, endTime);
        
        System.out.println("Duration: " + durationBetween);
        System.out.println("In minutes: " + durationBetween.toMinutes());
        
        // ChronoUnit for calculations
        long daysBetween = ChronoUnit.DAYS.between(start, end);
        long hoursBetween = ChronoUnit.HOURS.between(startTime, endTime);
        System.out.println("Days between: " + daysBetween);
        System.out.println("Hours between: " + hoursBetween);
        
        System.out.println();
    }

    static void formattingParsingDemo() {
        System.out.println("--- Formatting & Parsing ---");
        
        LocalDateTime now = LocalDateTime.now();
        
        // Predefined formatters
        System.out.println("ISO_DATE: " + now.format(DateTimeFormatter.ISO_DATE));
        System.out.println("ISO_DATE_TIME: " + now.format(DateTimeFormatter.ISO_DATE_TIME));
        
        // Custom pattern
        DateTimeFormatter custom = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println("Custom: " + now.format(custom));
        
        // Localized formatter
        DateTimeFormatter localized = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
            .withLocale(Locale.US);
        System.out.println("US Localized: " + now.format(localized));
        
        // Parsing
        LocalDate parsed = LocalDate.parse("25/12/2023", 
            DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        System.out.println("Parsed: " + parsed);
        
        // Parsing with default ISO
        LocalDateTime parsedISO = LocalDateTime.parse("2023-12-25T10:30:00");
        System.out.println("Parsed ISO: " + parsedISO);
        
        System.out.println("""
        
        Common Pattern Letters:
        y = year, M = month, d = day
        H = hour (0-23), h = hour (1-12)
        m = minute, s = second
        E = day name, a = AM/PM
        z = timezone name, Z = offset
        """);
    }

    static void temporalAdjustersDemo() {
        System.out.println("--- TemporalAdjusters ---");
        
        LocalDate today = LocalDate.now();
        
        // Built-in adjusters
        LocalDate firstDayOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate lastDayOfMonth = today.with(TemporalAdjusters.lastDayOfMonth());
        LocalDate firstDayOfYear = today.with(TemporalAdjusters.firstDayOfYear());
        LocalDate firstMonday = today.with(TemporalAdjusters.firstInMonth(DayOfWeek.MONDAY));
        LocalDate nextFriday = today.with(TemporalAdjusters.next(DayOfWeek.FRIDAY));
        
        System.out.println("First day of month: " + firstDayOfMonth);
        System.out.println("Last day of month: " + lastDayOfMonth);
        System.out.println("First Monday of month: " + firstMonday);
        System.out.println("Next Friday: " + nextFriday);
        
        // Custom adjuster
        TemporalAdjuster nextWorkday = temporal -> {
            LocalDate date = LocalDate.from(temporal);
            DayOfWeek dow = date.getDayOfWeek();
            int daysToAdd = switch (dow) {
                case FRIDAY -> 3;
                case SATURDAY -> 2;
                default -> 1;
            };
            return date.plusDays(daysToAdd);
        };
        
        LocalDate nextWork = today.with(nextWorkday);
        System.out.println("Next workday: " + nextWork);
    }
}
