package be.ucll.cloudnative.groep9.metrics;

import com.azure.spring.data.cosmos.core.ResponseDiagnostics;
import com.azure.spring.data.cosmos.core.ResponseDiagnosticsProcessor;

public class MetricResponseDiagnosticsProcessor implements ResponseDiagnosticsProcessor {
    @Override
    public void processResponseDiagnostics(ResponseDiagnostics responseDiagnostics) {
        if (responseDiagnostics == null) return;
        var stats = responseDiagnostics.getCosmosResponseStatistics();
        if (stats == null) return;
        CosmosMetrics.record(stats.getRequestCharge());
    }
}
