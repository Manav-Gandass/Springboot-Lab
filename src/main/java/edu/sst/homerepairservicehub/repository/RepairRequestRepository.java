package edu.sst.homerepairservicehub.repository;

import edu.sst.homerepairservicehub.model.RepairRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {

    List<RepairRequest> findByOwner_Id(Long ownerId);

    List<RepairRequest> findByOwner_IdOrderByIdAsc(Long ownerId);

    @Query("SELECT DISTINCT r FROM RepairRequest r JOIN r.tags t WHERE LOWER(t) = LOWER(:tag) ORDER BY r.id ASC")
    List<RepairRequest> findDistinctByTag(@Param("tag") String tag);
}
