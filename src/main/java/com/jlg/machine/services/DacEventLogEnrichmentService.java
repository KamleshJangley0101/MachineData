package com.jlg.machine.services;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jlg.machine.dto.BulkUserProfileResult;
import com.jlg.machine.dto.UserProfileSummary;

/**
 * Resolves the  userId on each machine's dacEventLog entry to a displayable
 * user (firstName/lastName/emailAddress) via UAM, without disturbing any other
 * field in the /ole/api/v1/machines response.
 */
@Service
public class DacEventLogEnrichmentService {

  private static final Logger LOG = LoggerFactory.getLogger(DacEventLogEnrichmentService.class);

  private static final String UNKNOWN_FIRST_NAME = "Unknown User";
  private static final String UNKNOWN = "Unknown";
  private static final String MACHINES_FIELD = "machines";
  private static final String DAC_EVENT_LOG_FIELD = "dacEventLog";
  private static final String USER_ID_FIELD = "userId";

  @Autowired
  UamService uamService;

  private final ObjectMapper objectMapper = new ObjectMapper();

  public String enrichWithUserProfiles(String machinesJson) {
    JsonNode root;
    try {
      root = objectMapper.readTree(machinesJson);
    } catch (Exception e) {
      LOG.warn("enrichWithUserProfiles - failed to parse machines response, returning it unmodified", e);
      return machinesJson;
    }

    Set<String> userIds = collectUserIds(root);
    if (userIds.isEmpty()) {
      return machinesJson;
    }

    Map<String, UserProfileSummary> profilesByUserId = resolveUserProfiles(userIds);
    applyEnrichment(root, profilesByUserId);

    try {
      return objectMapper.writeValueAsString(root);
    } catch (Exception e) {
      LOG.warn("enrichWithUserProfiles - failed to serialize enriched response, returning it unmodified", e);
      return machinesJson;
    }
  }

  private Set<String> collectUserIds(JsonNode root) {
    Set<String> userIds = new HashSet<>();
    for (JsonNode machine : root.path(MACHINES_FIELD)) {
      for (JsonNode dacEvent : machine.path(DAC_EVENT_LOG_FIELD)) {
        String userId = dacEvent.path(USER_ID_FIELD).asText(null);
        if (userId != null && !userId.isBlank()) {
          userIds.add(userId);
        }
      }
    }
    return userIds;
  }

  private Map<String, UserProfileSummary> resolveUserProfiles(Set<String> userIds) {
    Map<String, UserProfileSummary> profilesByUserId = new HashMap<>();
    try {
      List<BulkUserProfileResult> results = uamService.getUserProfiles(userIds);
      for (BulkUserProfileResult result : results) {
        if (BulkUserProfileResult.STATUS_PASS.equals(result.getStatus()) && result.getUser() != null) {
          profilesByUserId.put(result.getUserIdentifier(), result.getUser());
        }
      }
    } catch (Exception e) {
      LOG.warn("resolveUserProfiles - UAM profile lookup failed, all {} userId(s) will be marked as Unknown User",
          userIds.size(), e);
    }
    return profilesByUserId;
  }

  private void applyEnrichment(JsonNode root, Map<String, UserProfileSummary> profilesByUserId) {
    for (JsonNode machine : root.path(MACHINES_FIELD)) {
      for (JsonNode dacEvent : machine.path(DAC_EVENT_LOG_FIELD)) {
        if (!(dacEvent instanceof ObjectNode)) {
          continue;
        }
        String userId = dacEvent.path(USER_ID_FIELD).asText(null);
        if (userId == null || userId.isBlank()) {
          continue;
        }
        ObjectNode dacEventNode = (ObjectNode) dacEvent;
        UserProfileSummary profile = profilesByUserId.get(userId);
        if (profile != null) {
          dacEventNode.put("firstName", profile.getFirstName());
          dacEventNode.put("lastName", profile.getLastName());
          dacEventNode.put("emailAddress", profile.getEmailAddress());
        } else {
          dacEventNode.put("firstName", UNKNOWN_FIRST_NAME);
          dacEventNode.put("lastName", UNKNOWN);
          dacEventNode.put("emailAddress", UNKNOWN);
        }
      }
    }
  }
}
