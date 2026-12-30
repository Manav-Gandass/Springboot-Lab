package edu.sst.homerepairservicehub.repository;

import edu.sst.homerepairservicehub.model.RepairRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {

    List<RepairRequest> findByOwner_Id(Long ownerId);
}
