package com.sap.bfx.cockpit.service;

import com.sap.bfx.btp.ConnectivityUtils;
import com.sap.bfx.callback.AbstractAdapterHandlingService;
import com.sap.bfx.cockpit.service.FeedEntry;
import com.sap.bfx.cockpit.callback.CockpitAdapter;
import com.sap.bfx.cockpit.callback.FrontendParams;
import com.sap.bfx.cockpit.callback.FrontendSettings;
import com.sap.bfx.cockpit.callback.SearchParams;
import com.sap.bfx.workflow.TaskInstance;
import com.sap.bfx.workflow.WorkflowAdapter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service class for managing cockpit adapters and process instances.
 */
@Service
@Slf4j
public class CockpitService extends AbstractAdapterHandlingService<CockpitAdapter> {

    private Map<String, String> scenarioUrls;

    @Autowired
    private Environment environment;

    @Value("${forms.workflow.runtime.technicalDestination:SBPA_WORKFLOW_REST_TECHNICAL}")
    private String workflowTechnicalDestinationName;

    @Autowired(required = false)
    private WorkflowAdapter workflowAdapter;

    /**
     *
     * @param applicationContext
     */
    @Autowired
    public CockpitService(final ApplicationContext applicationContext) {
        super(applicationContext, CockpitAdapter.class);
    }

    /**
     * Initialize frontend settings using all available adapters.
     *
     * @param params Frontend parameters
     * @return Initialized frontend settings
     */
    public FrontendSettings init(FrontendParams params) {
        final var result = new FrontendSettings();

        this.getAllAdapters().forEach(a -> a.init(result, params));
        this.getAllAdapters().forEach(a -> result.getScenarios().addAll(a.findScenarios()));

        return result;
    }

    /**
     * Finds processes based on the provided search parameters.
     *
     * @param params Search parameters for filtering processes.
     * @return ProcessPage with matching items and total count.
     */
    public ProcessPage findProcesses(SearchParams params) {
        final var result = new ArrayList<ProcessAbstract>();
        final var totalCount = new AtomicInteger(0);
        this.getAllAdapters().forEach(a -> totalCount.addAndGet(a.findProcesses(result, params)));
        this.checkScenarioUrls();
        result.forEach(process -> {
            var scenarioUrl = lookupScenarioUrl(process.getScenarioName());
            if (StringUtils.isBlank(scenarioUrl)) {
                scenarioUrl = "http://localhost:8080";
            }
            process.setScenarioUrl(scenarioUrl);
        });
        return new ProcessPage(result, totalCount.get());
    }

    /**
     * Returns distinct non-blank values for the given field across all adapters,
     * merged and sorted alphabetically.
     *
     * @param field  logical field name (description, functionalId, additionalInformation)
     * @param search substring filter; empty string returns all values
     * @return sorted, deduplicated list of matching values
     */
    public List<String> findSuggestions(String field, String search) {
        final String column = switch (field) {
            case "functionalId" -> "functional_id";
            case "additionalInformation" -> "additional_information";
            default -> field; // "description" maps directly
        };
        final var merged = new TreeSet<String>();
        this.getAllAdapters().forEach(a -> merged.addAll(a.findSuggestions(column, search)));
        return new ArrayList<>(merged);
    }

    /**
     * Returns all feed entries for the given process, ordered by pos ASC, collected from all adapters.
     *
     * @param formId the process ID
     * @return ordered list of feed entries
     */
    @Transactional(readOnly = true)
    public List<FeedEntry> findFeeds(String formId) {
        final var result = new ArrayList<FeedEntry>();
        this.getAllAdapters().forEach(a -> result.addAll(a.findFeeds(formId)));
        result.sort(java.util.Comparator.comparingInt(FeedEntry::getPos));
        return result;
    }

    /**
     * Adds a new feed entry for the given process via the first available adapter.
     *
     * @param formId   the process ID
     * @param userNm   author (resolved from security context)
     * @param text     feed text
     * @param type     one of COMMENT, INFO, QUESTION, ANSWER
     * @param parentId parent entry ID for threading, or null for top-level
     * @return the persisted feed entry
     */
    @Transactional
    public FeedEntry addFeed(String formId, String userNm, String text, String type, String parentId) {
        for (final var adapter : this.getAllAdapters()) {
            final FeedEntry result = adapter.addFeed(formId, userNm, text, type, parentId);
            if (result != null) return result;
        }
        return null;
    }

    /**
     * Finds a single process by its ID across all adapters and resolves its scenario URL.
     * Used by proxy endpoints to determine which scenario app to forward requests to.
     *
     * @param id the process ID
     * @return the matching process with scenarioUrl populated, or empty if not found
     */
    public Optional<ProcessAbstract> findProcessById(String id) {
        for (final var adapter : this.getAllAdapters()) {
            final var process = adapter.findById(id);
            if (process != null) {
                this.checkScenarioUrls();
                var scenarioUrl = lookupScenarioUrl(process.getScenarioName());
                if (StringUtils.isBlank(scenarioUrl)) scenarioUrl = "http://localhost:8080";
                process.setScenarioUrl(scenarioUrl);
                return Optional.of(process);
            }
        }
        return Optional.empty();
    }

    private String lookupScenarioUrl(String scenarioName) {
        if (scenarioUrls == null || scenarioName == null) return null;
        String url = scenarioUrls.get(scenarioName);
        if (StringUtils.isNotBlank(url)) return url;
        // Normalized match: strip all non-alphanumeric chars and compare case-insensitively.
        // Handles e.g. "InvoiceApproval V1" matching config key "InvoiceApprovalV1".
        final String normalized = scenarioName.toLowerCase().replaceAll("[^a-z0-9]", "");
        return scenarioUrls.entrySet().stream()
                .filter(e -> normalized.equals(e.getKey().toLowerCase().replaceAll("[^a-z0-9]", "")))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }
    /**
     * Check and load scenario URLs if not already loaded.
     * Uses statically configured URLs from application properties when available
     */
    private void checkScenarioUrls() {
        if (this.scenarioUrls != null) {
            return;
        }
        final var configured = Binder.get(environment)
                .bind("forms.cockpit.scenario-urls", Bindable.mapOf(String.class, String.class))
                .orElse(null);
        if (configured != null && !configured.isEmpty()) {
            this.scenarioUrls = configured;
            return;
        }
        try {
            this.scenarioUrls = ConnectivityUtils.getAllScenarioUrls();
        } catch (Exception e) {
            log.warn("Cannot read scenario URLs from destinations", e);
        }
    }

    /**
     * Returns all SBPA workflow task instances for the given process.
     * Assumes the scenario app stored the SBPA workflow instance ID in {@code process.refId}
     * via {@code formsApi.setFormRefId(wfInstanceId)} after starting the workflow.
     * Returns an empty list when refId is blank, or when no WorkflowAdapter is available.
     *
     * @param processId the process ID
     * @return list of task instances, or empty list
     */
    public List<TaskInstance> getWorkflowTasks(String processId) {
        if (workflowAdapter == null) return List.of();
        final ProcessAbstract process = findProcessById(processId)
                .orElseThrow(() -> new com.sap.bfx.exception.NotFoundException("cannot find process with id '" + processId + "'"));
        if (StringUtils.isBlank(process.getRefId())) return List.of();
        return workflowAdapter.getTasksByWfInstId(workflowTechnicalDestinationName, process.getRefId());
    }
}