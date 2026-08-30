package be.ucll.cloudnative.groep9.metrics;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class MetricsFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(MetricsFilter.class);

    @Value("${app.instance-id:${server.port:8080}}")
    private String instanceId;
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        final long opsBefore = CosmosMetrics.getOperations();
        final double ruBefore = CosmosMetrics.getRequestUnits();
        final long callsBefore = CosmosMetrics.getRepositoryCalls();
        final long start = System.nanoTime();
        response.setHeader("X-Instance", instanceId);
        try {
            chain.doFilter(request, response);
        }finally {
            final long ms = (System.nanoTime() - start) / 1_000_000;
            log.info("[{}] {} {} -> {} repo-calls, {} gerapporteerde ops, {} RU, {} ms",
                    instanceId,
                    request.getMethod(),
                    request.getRequestURI(),
                    CosmosMetrics.getRepositoryCalls() - callsBefore,
                    CosmosMetrics.getOperations() - opsBefore,
                    String.format("%.2f", CosmosMetrics.getRequestUnits() - ruBefore),
                    ms);
        }
    }
}
