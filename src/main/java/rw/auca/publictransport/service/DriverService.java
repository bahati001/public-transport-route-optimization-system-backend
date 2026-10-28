
package rw.auca.publictransport.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rw.auca.publictransport.entity.Bus;
import rw.auca.publictransport.entity.Driver;
import rw.auca.publictransport.entity.Route;
import rw.auca.publictransport.repository.BusRepository;
import rw.auca.publictransport.repository.DriverRepository;
import rw.auca.publictransport.repository.RouteRepository;

@Service
public class DriverService extends AbstractCrudService<Driver> {

    private final DriverRepository driverRepository;
    private final RouteRepository routeRepository;
    private final BusRepository busRepository;

    public DriverService(
            DriverRepository repository,
            RouteRepository routeRepository,
            BusRepository busRepository) {
        super(repository);
        this.driverRepository = repository;
        this.routeRepository = routeRepository;
        this.busRepository = busRepository;
    }

    // C1: Find drivers by route name.
    public List<Driver> findDriversByRouteName(String name) {
        return driverRepository.findDriversByRouteName(name);
    }

    // D3: Add a route to a driver.
    @Transactional
    public String addRouteToDriver(UUID driverId, UUID routeId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The driver with that id does not exist"));

        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "That route does not exist"));

        boolean alreadyAssigned = driver.getRoutes().stream()
                .anyMatch(r -> r.getId().equals(routeId));

        if (alreadyAssigned) {
            throw new IllegalStateException(
                    "The driver already has that route");
        }

        driver.getRoutes().add(route);
        driverRepository.save(driver);

        return "Route added to the driver";
    }

    // D4: Change a driver's bus.
    @Transactional
    public String changeBus(UUID driverId, String busNumber) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The driver with that id does not exist"));

        Bus bus = busRepository.findAll().stream()
                .filter(b -> String.valueOf(b.getBusNumber())
                        .equals(busNumber))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "The bus with that busNumber does not exist"));

        boolean taken = driverRepository.findAll().stream()
                .anyMatch(d -> !d.getId().equals(driverId)
                        && d.getBus() != null
                        && String.valueOf(d.getBus().getBusNumber())
                                .equals(busNumber));

        if (taken) {
            throw new IllegalStateException(
                    "That bus is taken by another driver");
        }

        driver.setBus(bus);
        driverRepository.save(driver);

        return "Bus changed successfully";
    }
}
