package com.grantcompliance.portal.repository;

import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Read-only aggregate query for BR-004 (kept separate from the template-owned repository).
 *
 * <p>behavior_id: BR-004 | source: BRD section 6 BR-004; design contract PERSISTENCE section |
 * confidence: derived. Returns null when no rows match.
 */
public interface GrantSubmissionQueryRepository extends Repository<GrantSubmissionEntity, String> {

    @Query("select sum(g.amount) from GrantSubmissionEntity g where g.donorUsername = :donor"
            + " and g.outcome = :outcome and g.submittedOn >= :from and g.submittedOn < :to")
    BigDecimal sumAmountByDonorAndOutcomeBetween(
            @Param("donor") String donor,
            @Param("outcome") String outcome,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);
}
