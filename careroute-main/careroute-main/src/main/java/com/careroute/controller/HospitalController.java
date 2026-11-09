package com.careroute.controller;

import com.careroute.dto.HospitalResponseDto;
import com.careroute.dto.MatchRequestDto;
import com.careroute.service.HospitalService;
import com.careroute.service.MatchingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hospitals")
@CrossOrigin(origins = "*")
public class HospitalController {

    private final MatchingService matchingService;
    private final HospitalService hospitalService;

    public HospitalController(MatchingService matchingService, HospitalService hospitalService) {
        this.matchingService = matchingService;
        this.hospitalService = hospitalService;
    }

    @PostMapping("/match")
    public ResponseEntity<List<HospitalResponseDto>> matchHospitals(@RequestBody MatchRequestDto request) {
        List<HospitalResponseDto> recommendations = matchingService.matchHospitals(request);
        return ResponseEntity.ok(recommendations);
    }

    @GetMapping
    public ResponseEntity<List<HospitalResponseDto>> getAllHospitals() {
        return ResponseEntity.ok(hospitalService.getAllHospitals());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospitalResponseDto> getHospitalById(@PathVariable Integer id) {
        return ResponseEntity.ok(hospitalService.getHospitalById(id));
    }

    @PutMapping("/{id}/beds")
    public ResponseEntity<HospitalResponseDto> updateIcuBeds(@PathVariable Integer id, @RequestBody Map<String, Integer> payload) {
        Integer availableBeds = payload.getOrDefault("availableBeds", payload.get("beds"));
        if (availableBeds == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(hospitalService.updateIcuBeds(id, availableBeds));
    }
}