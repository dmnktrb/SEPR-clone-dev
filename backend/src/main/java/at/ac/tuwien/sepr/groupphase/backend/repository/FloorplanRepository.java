package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FloorplanRepository extends JpaRepository<Floorplan, Long> {
    Floorplan getFloorplanByName(String floorplanName);

    Optional<Floorplan> findByName(String name);
}