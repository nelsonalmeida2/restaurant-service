package pt.nelsonalmeida.restaurant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.nelsonalmeida.restaurant.dto.AvailabilitySlotRequest;
import pt.nelsonalmeida.restaurant.dto.AvailabilitySlotResponse;
import pt.nelsonalmeida.restaurant.service.AvailabilitySlotService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class AvailabilitySlotController {

    private final AvailabilitySlotService availabilitySlotService;

    @PostMapping("/{restaurantId}/slots")
    public ResponseEntity<AvailabilitySlotResponse> create(
            @PathVariable UUID restaurantId,
            @Valid @RequestBody AvailabilitySlotRequest request) {
        AvailabilitySlotResponse createdSlot = availabilitySlotService.createSlot(restaurantId, request);
        return new ResponseEntity<>(createdSlot, HttpStatus.CREATED);
    }

    @GetMapping("/{restaurantId}/slots")
    public ResponseEntity<List<AvailabilitySlotResponse>> getSlots(
            @PathVariable UUID restaurantId,
            @RequestParam LocalDate date) {
        return ResponseEntity.ok(availabilitySlotService.getSlots(restaurantId, date));
    }

    // --- NOVO ENDPOINT PARA O FEIGN CLIENT ---
    @GetMapping("/{restaurantId}/availability")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable UUID restaurantId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            @RequestParam("partySize") int partySize) {

        boolean isAvailable = availabilitySlotService.hasAvailability(restaurantId, date, partySize);
        return ResponseEntity.ok(isAvailable);
    }


    // --- NOVO ENDPOINT PARA LIBERTAR LUGARES ---
    @PostMapping("/{restaurantId}/availability/release")
    public ResponseEntity<Void> releaseSeats(
            @PathVariable UUID restaurantId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            @RequestParam("partySize") int partySize) {

        availabilitySlotService.freeUpSeats(restaurantId, date, partySize, "Cancellation/Release via API");

        return ResponseEntity.ok().build();
    }
}