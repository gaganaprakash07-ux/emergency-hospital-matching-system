package com.careroute.controller;

import com.careroute.dto.ReferralRequestDto;
import com.careroute.dto.ReferralResponseDto;
import com.careroute.dto.StatusUpdateDto;
import com.careroute.service.ReferralService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/referrals")
@CrossOrigin(origins = "*")
public class ReferralController {

    private final ReferralService referralService;

    public ReferralController(ReferralService referralService) {
        this.referralService = referralService;
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ReferralResponseDto> updateReferralStatus(
            @PathVariable String id,
            @RequestBody StatusUpdateDto statusUpdate) {
        return ResponseEntity.ok(referralService.updateStatus(id, statusUpdate.getStatus(), statusUpdate.getRejectionReason()));
    }

    @PostMapping
    public ResponseEntity<ReferralResponseDto> createReferral(@RequestBody ReferralRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(referralService.createReferral(request));
    }

    @PostMapping("/{id}/alternative")
    public ResponseEntity<ReferralResponseDto> createNextAlternative(@PathVariable String id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(referralService.createNextAlternativeReferral(id));
    }

    @GetMapping
    public ResponseEntity<List<ReferralResponseDto>> getAllReferrals() {
        return ResponseEntity.ok(referralService.getAllReferrals());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReferralResponseDto> getReferralById(@PathVariable String id) {
        return ResponseEntity.ok(referralService.getReferralById(id));
    }
}