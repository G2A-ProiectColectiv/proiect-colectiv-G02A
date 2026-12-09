package ro.rentalplatform.report.target;

import ro.rentalplatform.report.domain.ReportTargetType;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/** Rezolvă elementul raportat pe baza tipului, fără acces la repository-urile altor module. */
public interface ReportTargetResolver {

    boolean supports(ReportTargetType type);

    Optional<ReportTarget> resolve(Long id);

    Map<Long, ReportTarget> resolveBatch(Collection<Long> ids);
}
