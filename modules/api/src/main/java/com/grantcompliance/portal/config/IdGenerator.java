package com.grantcompliance.portal.config;

/**
 * Source of entity identifiers; injectable so tests can use a fake.
 *
 * <p>behavior_id: BR-009 (persist every submission) | source: design contract ASSUMPTION-API-11 |
 * confidence: assumption.
 */
public interface IdGenerator {

    String next();
}
