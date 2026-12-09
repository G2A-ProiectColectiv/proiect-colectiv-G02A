package ro.rentalplatform.rentalrequest.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.rentalplatform.rentalrequest.domain.RentalRequest;
import ro.rentalplatform.rentalrequest.domain.RequestStatus;

import java.util.Collection;
import java.util.List;

public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long>,
        JpaSpecificationExecutor<RentalRequest> {

    Page<RentalRequest> findByTenantIdAndStatus(Long tenantId, RequestStatus status, Pageable pageable);

    Page<RentalRequest> findByTenantId(Long tenantId, Pageable pageable);

    Page<RentalRequest> findByTenantIdAndStatusNot(Long tenantId, RequestStatus excludedStatus, Pageable pageable);

    Page<RentalRequest> findByTenantIdAndStatusIn(Long tenantId, Collection<RequestStatus> statuses, Pageable pageable);

    List<RentalRequest> findByTenantId(Long tenantId);

    @Query("SELECT r.id FROM RentalRequest r WHERE r.tenant.id = :tenantId AND r.status <> ro.rentalplatform.rentalrequest.domain.RequestStatus.DELETED")
    List<Long> findNonDeletedIdsByTenantId(@Param("tenantId") Long tenantId);

    @Modifying
    @Query("UPDATE RentalRequest r SET r.status = :status WHERE r.tenant.id = :tenantId AND r.status <> ro.rentalplatform.rentalrequest.domain.RequestStatus.DELETED")
    void markAllAsDeletedForTenant(@Param("tenantId") Long tenantId, @Param("status") RequestStatus status);

    @Query("SELECT r FROM RentalRequest r JOIN FETCH r.tenant WHERE r.id IN :ids")
    List<RentalRequest> findAllWithTenantByIdIn(@Param("ids") Collection<Long> ids);

    @Query("SELECT r.tenant.id, COUNT(r) FROM RentalRequest r WHERE r.tenant.id IN :tenantIds GROUP BY r.tenant.id")
    List<Object[]> countGroupedByTenantIds(@Param("tenantIds") Collection<Long> tenantIds);
}

