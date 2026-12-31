package com.esu.eldercare.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

/**
 * Load-test support endpoint.
 * Enabled only when app.load.enabled=true (default: true).
 *
 * GET /api/load/cpu?ms=50  – burns CPU for approximately `ms` milliseconds
 *                            so CPU-based HPA reacts during k6 test runs.
 *
 * This endpoint is NOT connected to any real healthcare logic.
 */
@RestController
@RequestMapping("/api/load")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.load.enabled", havingValue = "true", matchIfMissing = true)
public class LoadController {

    private final MeterRegistry meterRegistry;

    @GetMapping("/cpu")
    public LoadResponse burnCpu(@RequestParam(defaultValue = "50") long ms) {

        Counter.builder("eldercare.load.cpu.calls")
                .description("Number of load/cpu endpoint calls")
                .register(meterRegistry)
                .increment();

        // Clamp to a safe range: 1 ms – 10 s
        ms = Math.max(1, Math.min(ms, 10_000));

        long start = System.nanoTime();
        long deadline = start + ms * 1_000_000L;
        long dummy = 0;

        // Simple busy-loop: keeps CPU busy without sleeping
        while (System.nanoTime() < deadline) {
            dummy += (long) Math.sqrt(dummy + 1);
        }

        long elapsed = (System.nanoTime() - start) / 1_000_000;
        return new LoadResponse(ms, elapsed, dummy);
    }

    /** Response carrying burn duration to prevent the JIT from dead-code-eliminating the loop. */
    record LoadResponse(long requestedMs, long actualMs, long dummy) {}
}
