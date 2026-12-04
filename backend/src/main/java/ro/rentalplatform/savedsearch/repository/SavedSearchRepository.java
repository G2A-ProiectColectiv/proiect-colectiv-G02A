package ro.rentalplatform.savedsearch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;
import ro.rentalplatform.savedsearch.domain.SavedSearch;

import java.util.List;

@Repository
public interface SavedSearchRepository extends JpaRepository<SavedSearch, Long> {

    List<SavedSearch> findByUserIdOrderByCreatedAtDescIdDesc(Long userId);

    long countByUserId(Long userId);

    /** Pentru alertele din etapa 2.10. */
    List<SavedSearch> findByFrequency(AlertFrequency frequency);

    @Modifying
    @Query("delete from SavedSearch s where s.userId = :userId")
    int deleteAllByUserId(@Param("userId") Long userId);
}
