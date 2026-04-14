package support;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.platform.engine.FilterResult;
import org.junit.platform.engine.TestDescriptor;
import org.junit.platform.engine.discovery.ClassNameFilter;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.PostDiscoveryFilter;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

public final class TcTestRunner {
    private TcTestRunner() {
    }

    public static void runByTcId(String tcId) {
        AtomicInteger selected = new AtomicInteger();

        PostDiscoveryFilter tcFilter = descriptor -> {
            if (descriptor.getType() != TestDescriptor.Type.TEST) {
                return FilterResult.included("container");
            }
            String displayName = descriptor.getDisplayName();
            boolean include = displayName.contains(tcId);
            if (include) {
                selected.incrementAndGet();
            }
            return include ? FilterResult.included("matched tc") : FilterResult.excluded("different tc");
        };

        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("tests"))
                .filters(ClassNameFilter.includeClassNamePatterns(".*Tests"), tcFilter)
                .build();

        SummaryGeneratingListener summary = new SummaryGeneratingListener();
        Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(new TestExecutionListener[] { summary });
        launcher.execute(request);

        if (selected.get() == 0) {
            throw new IllegalArgumentException("No JUnit test found for " + tcId);
        }

        long failures = summary.getSummary().getTotalFailureCount();
        if (failures > 0) {
            Throwable failure = summary.getSummary().getFailures().get(0).getException();
            String message = JiraReporter.failureSummary(failure);
            throw new AssertionError("Test " + tcId + " failed through unified runner: " + message, failure);
        }
    }
}