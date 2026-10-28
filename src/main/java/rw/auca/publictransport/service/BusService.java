
package rw.auca.publictransport.service;

import java.util.List;

import org.springframework.stereotype.Service;

import rw.auca.publictransport.entity.Bus;
import rw.auca.publictransport.repository.BusRepository;

@Service
public class BusService extends AbstractCrudService<Bus> {

    private final BusRepository busRepository;

    public BusService(BusRepository repository) {
        super(repository);
        this.busRepository = repository;
    }

    // C2: Find buses that have no assigned driver.
    public List<Bus> findFreeBuses() {
        return busRepository.findFreeBuses();
    }
}
