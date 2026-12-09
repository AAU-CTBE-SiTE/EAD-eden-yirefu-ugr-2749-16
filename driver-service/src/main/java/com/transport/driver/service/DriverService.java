package com.transport.driver.service;

import com.transport.driver.model.Driver;
import com.transport.driver.repository.DriverRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverService {

    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }


    public Driver createDriver(Driver driver) {
        return driverRepository.save(driver);
    }


    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }


    public Driver getDriverById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Driver not found with ID: " + id));
    }


    public Driver updateDriver(Long id, Driver updatedDriver) {

        Driver existingDriver = getDriverById(id);

        existingDriver.setFullName(updatedDriver.getFullName());
        existingDriver.setLicenseNumber(updatedDriver.getLicenseNumber());
        existingDriver.setPhoneNumber(updatedDriver.getPhoneNumber());
        existingDriver.setEmail(updatedDriver.getEmail());
        existingDriver.setStatus(updatedDriver.getStatus());

        return driverRepository.save(existingDriver);
    }


    public void deleteDriver(Long id) {
        Driver driver = getDriverById(id);
        driverRepository.delete(driver);
    }
}
