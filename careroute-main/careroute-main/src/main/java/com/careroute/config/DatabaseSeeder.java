package com.careroute.config;

import com.careroute.entity.Doctor;
import com.careroute.entity.Hospital;
import com.careroute.entity.HospitalEquipment;
import com.careroute.entity.HospitalSpeciality;
import com.careroute.repository.DoctorRepository;
import com.careroute.repository.HospitalEquipmentRepository;
import com.careroute.repository.HospitalRepository;
import com.careroute.repository.HospitalSpecialityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);

    private final HospitalRepository hospitalRepository;
    private final HospitalSpecialityRepository specialityRepository;
    private final DoctorRepository doctorRepository;
    private final HospitalEquipmentRepository equipmentRepository;

    public DatabaseSeeder(HospitalRepository hospitalRepository,
                          HospitalSpecialityRepository specialityRepository,
                          DoctorRepository doctorRepository,
                          HospitalEquipmentRepository equipmentRepository) {
        this.hospitalRepository = hospitalRepository;
        this.specialityRepository = specialityRepository;
        this.doctorRepository = doctorRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    public void run(String... args) {
        if (hospitalRepository.count() > 0) {
            log.info("Hospital database already populated. Skipping seeder.");
            return;
        }

        log.info("Fresh database detected. Auto-seeding initial hospital network...");

        // 1. CityCare Multispeciality Hospital
        Hospital h1 = new Hospital();
        h1.setHospitalName("CityCare Multispeciality Hospital");
        h1.setAddress("Residency Road");
        h1.setCity("Bengaluru");
        h1.setState("Karnataka");
        h1.setPincode("560025");
        h1.setPhone("08023456789");
        h1.setLatitude(12.9719);
        h1.setLongitude(77.6011);
        h1.setTotalIcuBeds(20);
        h1.setAvailableIcuBeds(4);
        h1.setDoctorStatus("Listed");
        h1.setEquipmentStatus("Listed");
        h1.setHospitalStatus("Available");
        h1 = hospitalRepository.save(h1);

        specialityRepository.saveAll(List.of(
                new HospitalSpeciality(h1, "Cardiology", true),
                new HospitalSpeciality(h1, "Emergency Medicine", true),
                new HospitalSpeciality(h1, "Critical Care", true)
        ));
        doctorRepository.saveAll(List.of(
                new Doctor(h1, "Dr. Rajesh Kumar", "Cardiology", "Available"),
                new Doctor(h1, "Dr. Priya Sharma", "Emergency Medicine", "Available")
        ));
        equipmentRepository.saveAll(List.of(
                new HospitalEquipment(h1, "Ventilator", true),
                new HospitalEquipment(h1, "ECG Machine", true),
                new HospitalEquipment(h1, "Defibrillator", true)
        ));

        // 2. St. Mary's Medical Centre
        Hospital h2 = new Hospital();
        h2.setHospitalName("St. Mary's Medical Centre");
        h2.setAddress("Richmond Town");
        h2.setCity("Bengaluru");
        h2.setState("Karnataka");
        h2.setPincode("560025");
        h2.setPhone("08023456780");
        h2.setLatitude(12.9668);
        h2.setLongitude(77.6068);
        h2.setTotalIcuBeds(15);
        h2.setAvailableIcuBeds(2);
        h2.setDoctorStatus("Listed");
        h2.setEquipmentStatus("Listed");
        h2.setHospitalStatus("Available");
        h2 = hospitalRepository.save(h2);

        specialityRepository.saveAll(List.of(
                new HospitalSpeciality(h2, "Emergency Medicine", true),
                new HospitalSpeciality(h2, "Orthopedics", true)
        ));
        doctorRepository.saveAll(List.of(
                new Doctor(h2, "Dr. Anil Menon", "Orthopedics", "Available"),
                new Doctor(h2, "Dr. Sunita Rao", "Emergency Medicine", "Available")
        ));
        equipmentRepository.saveAll(List.of(
                new HospitalEquipment(h2, "Ventilator", true),
                new HospitalEquipment(h2, "Patient Monitor", true)
        ));

        // 3. NorthStar Emergency Centre
        Hospital h3 = new Hospital();
        h3.setHospitalName("NorthStar Emergency Centre");
        h3.setAddress("Vasanth Nagar");
        h3.setCity("Bengaluru");
        h3.setState("Karnataka");
        h3.setPincode("560052");
        h3.setPhone("08023456782");
        h3.setLatitude(12.9892);
        h3.setLongitude(77.5946);
        h3.setTotalIcuBeds(12);
        h3.setAvailableIcuBeds(3);
        h3.setDoctorStatus("Listed");
        h3.setEquipmentStatus("Not Listed");
        h3.setHospitalStatus("Available");
        h3 = hospitalRepository.save(h3);

        specialityRepository.saveAll(List.of(
                new HospitalSpeciality(h3, "Cardiology", true),
                new HospitalSpeciality(h3, "Neurology", true),
                new HospitalSpeciality(h3, "Critical Care", true)
        ));
        doctorRepository.save(new Doctor(h3, "Dr. Vikram Seth", "Neurology", "Available"));

        // 4. GreenCross General Hospital
        Hospital h4 = new Hospital();
        h4.setHospitalName("GreenCross General Hospital");
        h4.setAddress("Wilson Garden");
        h4.setCity("Bengaluru");
        h4.setState("Karnataka");
        h4.setPincode("560027");
        h4.setPhone("08023456781");
        h4.setLatitude(12.9538);
        h4.setLongitude(77.5984);
        h4.setTotalIcuBeds(10);
        h4.setAvailableIcuBeds(0);
        h4.setDoctorStatus("Not Listed");
        h4.setEquipmentStatus("Listed");
        h4.setHospitalStatus("Limited");
        h4 = hospitalRepository.save(h4);

        specialityRepository.save(new HospitalSpeciality(h4, "General Surgery", true));
        equipmentRepository.saveAll(List.of(
                new HospitalEquipment(h4, "Ventilator", true),
                new HospitalEquipment(h4, "ECG Machine", true)
        ));

        log.info("Auto-seeding completed: 4 hospitals, specialities, doctors, and equipment seeded.");
    }
}