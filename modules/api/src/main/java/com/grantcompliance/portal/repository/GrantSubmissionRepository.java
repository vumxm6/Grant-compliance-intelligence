package com.grantcompliance.portal.repository;

import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrantSubmissionRepository extends JpaRepository<GrantSubmissionEntity, String> {
}
