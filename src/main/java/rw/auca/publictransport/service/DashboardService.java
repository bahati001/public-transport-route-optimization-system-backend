
package rw.auca.publictransport.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import rw.auca.publictransport.entity.TripStatus;
import rw.auca.publictransport.repository.BusRepository;
import rw.auca.publictransport.repository.DriverRepository;
import rw.auca.publictransport.repository.FareReceiptRepository;
import rw.auca.publictransport.repository.PassengerRepository;
import rw.auca.publictransport.repository.TripRepository;

@Service
public class DashboardService {

    private final PassengerRepository passengerRepository;
    private final DriverRepository driverRepository;
    private final BusRepository busRepository;
    private final TripRepository tripRepository;
    private final FareReceiptRepository fareReceiptRepository;

    public DashboardService(
            PassengerRepository passengerRepository,
            DriverRepository driverRepository,
            BusRepository busRepository,
            TripRepository tripRepository,
            FareReceiptRepository fareReceiptRepository) {

        this.passengerRepository = passengerRepository;
        this.driverRepository = driverRepository;
        this.busRepository = busRepository;
        this.tripRepository = tripRepository;
        this.fareReceiptRepository = fareReceiptRepository;
    }

    public Map<String, Long> getSummary() {
        Map<String, Long> summary = new LinkedHashMap<>();

        summary.put("passengers", passengerRepository.count());
        summary.put("drivers", driverRepository.count());
        summary.put("freeBuses",
                (long) busRepository.findFreeBuses().size());
        summary.put("tripsToday",
                tripRepository.countByTripDate(LocalDate.now()));
        summary.put("booked",
                tripRepository.countByStatus(TripStatus.BOOKED));
        summary.put("fareReceipts", fareReceiptRepository.count());

        return summary;
    }
}
