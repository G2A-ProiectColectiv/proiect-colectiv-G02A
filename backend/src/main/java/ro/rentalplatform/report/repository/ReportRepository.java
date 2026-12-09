package ro.rentalplatform.report.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface ReportRepository extends JpaRepository<Report, Long> {

    boolean existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
            Long reporterId,
            ReportTargetType targetType,
            Long targetId,
            ReportStatus status
    );

    long countByReporterIdAndCreatedAtAfter(Long reporterId, Instant since);

    List<Report> findByTargetTypeAndTargetIdAndStatus(
            ReportTargetType targetType,
            Long targetId,
            ReportStatus status
    );

    List<Report> findByTargetTypeAndTargetIdOrderByCreatedAtDescIdDesc(
            ReportTargetType targetType,
            Long targetId
    );

    @Query("""
            SELECT r.targetId, COUNT(r)
            FROM Report r
            WHERE r.targetType = :targetType
              AND r.targetId IN :targetIds
              AND r.status = :status
            GROUP BY r.targetId
            """)
    List<Object[]> countByTargetTypeAndTargetIdsAndStatus(
            @Param("targetType") ReportTargetType targetType,
            @Param("targetIds") Collection<Long> targetIds,
            @Param("status") ReportStatus status
    );

    @Query("""
            SELECT DISTINCT r.targetId
            FROM Report r
            WHERE r.targetType = :targetType
              AND r.status = :status
            """)
    Set<Long> findDistinctTargetIdsByTargetTypeAndStatus(
            @Param("targetType") ReportTargetType targetType,
            @Param("status") ReportStatus status
    );

    @Modifying
    @Query("UPDATE Report r SET r.reporterId = NULL WHERE r.reporterId = :userId")
    void clearReporterByUserId(@Param("userId") Long userId);

    /**
     * Grupează rapoartele pe element {@code (target_type, target_id)}, sortate implicit după numărul
     * de rapoarte deschise descrescător și apoi după data ultimului raport (RAP-07).
     */
    @Query(value = """
            WITH grouped AS (
                SELECT
                    r.target_type AS target_type,
                    r.target_id AS target_id,
                    COUNT(*) FILTER (WHERE r.status = 'NEW') AS open_count,
                    (
                        SELECT r2.reason
                        FROM reports r2
                        WHERE r2.target_type = r.target_type
                          AND r2.target_id = r.target_id
                        GROUP BY r2.reason
                        ORDER BY
                            SUM(CASE WHEN r2.status = 'NEW' THEN 1 ELSE 0 END) DESC,
                            COUNT(*) DESC,
                            MAX(r2.created_at) DESC
                        LIMIT 1
                    ) AS top_reason,
                    MAX(r.created_at) AS last_report_at,
                    CASE
                        WHEN COUNT(*) FILTER (WHERE r.status = 'NEW') > 0 THEN 'NEW'
                        ELSE (
                            SELECT r3.status
                            FROM reports r3
                            WHERE r3.target_type = r.target_type
                              AND r3.target_id = r.target_id
                            ORDER BY r3.created_at DESC, r3.id DESC
                            LIMIT 1
                        )
                    END AS group_status
                FROM reports r
                WHERE (CAST(:targetType AS VARCHAR) IS NULL OR r.target_type = CAST(:targetType AS VARCHAR))
                  AND (CAST(:reason AS VARCHAR) IS NULL OR EXISTS (
                      SELECT 1
                      FROM reports rr
                      WHERE rr.target_type = r.target_type
                        AND rr.target_id = r.target_id
                        AND rr.reason = CAST(:reason AS VARCHAR)
                  ))
                GROUP BY r.target_type, r.target_id
            )
            SELECT
                target_type AS "targetType",
                target_id AS "targetId",
                open_count AS "openCount",
                top_reason AS "topReason",
                last_report_at AS "lastReportAt",
                group_status AS "status"
            FROM grouped
            WHERE (CAST(:status AS VARCHAR) IS NULL OR group_status = CAST(:status AS VARCHAR))
            ORDER BY open_count DESC, last_report_at DESC, target_type ASC, target_id ASC
            """,
            countQuery = """
            WITH grouped AS (
                SELECT
                    r.target_type AS target_type,
                    r.target_id AS target_id,
                    CASE
                        WHEN COUNT(*) FILTER (WHERE r.status = 'NEW') > 0 THEN 'NEW'
                        ELSE (
                            SELECT r3.status
                            FROM reports r3
                            WHERE r3.target_type = r.target_type
                              AND r3.target_id = r.target_id
                            ORDER BY r3.created_at DESC, r3.id DESC
                            LIMIT 1
                        )
                    END AS group_status
                FROM reports r
                WHERE (CAST(:targetType AS VARCHAR) IS NULL OR r.target_type = CAST(:targetType AS VARCHAR))
                  AND (CAST(:reason AS VARCHAR) IS NULL OR EXISTS (
                      SELECT 1
                      FROM reports rr
                      WHERE rr.target_type = r.target_type
                        AND rr.target_id = r.target_id
                        AND rr.reason = CAST(:reason AS VARCHAR)
                  ))
                GROUP BY r.target_type, r.target_id
            )
            SELECT COUNT(*)
            FROM grouped
            WHERE (CAST(:status AS VARCHAR) IS NULL OR group_status = CAST(:status AS VARCHAR))
            """,
            nativeQuery = true)
    Page<ReportGroupProjection> findGroupedReports(
            @Param("targetType") String targetType,
            @Param("status") String status,
            @Param("reason") String reason,
            Pageable pageable
    );
}
