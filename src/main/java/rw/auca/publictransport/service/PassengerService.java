
package rw.auca.publictransport.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import rw.auca.publictransport.entity.Passenger;
import rw.auca.publictransport.repository.DriverRepository;
import rw.auca.publictransport.repository.PassengerRepository;

@Service
public class PassengerService extends AbstractCrudService<Passenger> {

    private final PassengerRepository passengerRepository;
    private final DriverRepository driverRepository;

    public PassengerService(
            PassengerRepository passengerRepository,
            DriverRepository driverRepository) {

        super(passengerRepository);
        this.passengerRepository = passengerRepository;
        this.driverRepository = driverRepository;
    }

    public List<Passenger> findByLastName(String lastName) {
        return passengerRepository
                .findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    public List<Passenger> findPassengersOfDriver(UUID driverId) {
        if (!driverRepository.existsById(driverId)) {
            throw new IllegalArgumentException(
                    "The driver with that id does not exist");
        }

        return passengerRepository.findPassengersOfDriver(driverId);
    }
}
