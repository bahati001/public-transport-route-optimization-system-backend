
package rw.auca.publictransport.service;

import java.util.List;

import org.springframework.stereotype.Service;

import rw.auca.publictransport.entity.Route;
import rw.auca.publictransport.repository.RouteRepository;

@Service
public class RouteService extends AbstractCrudService<Route> {

    private final RouteRepository routeRepository;

    public RouteService(RouteRepository repository) {
        super(repository);
        this.routeRepository = repository;
    }

    // C3: Find routes that no driver holds
    public List<Route> findUnusedRoutes() {
        return routeRepository.findUnusedRoutes();
    }
}
