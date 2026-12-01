package br.com.pix.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class PixMetrics {

    private final Counter paymentInitiated;
    private final Timer paymentSettledLatency;
    private final Counter dictCacheHit;
    private final Counter dictCacheMiss;
    private final Counter icomOutboundErrors;
    private final Counter idempotencyReplay;

    public PixMetrics(MeterRegistry registry) {
        this.paymentInitiated = registry.counter("pix_payment_initiated_total");
        this.paymentSettledLatency = registry.timer("pix_payment_settled_latency");
        this.dictCacheHit = registry.counter("dict_lookup_cache_hit_total");
        this.dictCacheMiss = registry.counter("dict_lookup_cache_miss_total");
        this.icomOutboundErrors = registry.counter("icom_message_outbound_errors_total");
        this.idempotencyReplay = registry.counter("idempotency_replay_total");
    }

    public void paymentInitiated() {
        paymentInitiated.increment();
    }

    public Timer.Sample startSettlementTimer() {
        return Timer.start();
    }

    public void recordSettlement(Timer.Sample sample) {
        sample.stop(paymentSettledLatency);
    }

    public void dictCacheHit() {
        dictCacheHit.increment();
    }

    public void dictCacheMiss() {
        dictCacheMiss.increment();
    }

    public void icomOutboundError() {
        icomOutboundErrors.increment();
    }

    public void idempotencyReplay() {
        idempotencyReplay.increment();
    }
}