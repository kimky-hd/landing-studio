package com.studio.gateway.service;

import com.google.gson.Gson;
import jakarta.servlet.AsyncContext;
import jakarta.servlet.AsyncEvent;
import jakarta.servlet.AsyncListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Thread-safe RBAC-enforced Server-Sent Events (SSE) hub pushing sub-second
 * telemetry events, incoming leads, and dashboard mutations to authorized clients.
 */
public final class RealtimeEventBus {

    private static final Logger LOGGER = LoggerFactory.getLogger(RealtimeEventBus.class);
    private static final Gson GSON = new Gson();
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final RealtimeEventBus INSTANCE = new RealtimeEventBus();

    private final ConcurrentHashMap<String, Subscriber> subscribers = new ConcurrentHashMap<>();
    private final ScheduledExecutorService heartbeatScheduler;

    private RealtimeEventBus() {
        this.heartbeatScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ls-sse-heartbeat");
            t.setDaemon(true);
            return t;
        });
        this.heartbeatScheduler.scheduleAtFixedRate(this::sendHeartbeats, 20, 20, TimeUnit.SECONDS);
    }

    public static RealtimeEventBus getInstance() {
        return INSTANCE;
    }

    public void shutdown() {
        for (String id : List.copyOf(subscribers.keySet())) {
            removeSubscriber(id, true);
        }
        heartbeatScheduler.shutdownNow();
    }

    public String register(
            HttpServletRequest req,
            HttpServletResponse resp,
            boolean isAdmin,
            List<Integer> allowedPageIds,
            Integer filterPageId,
            Map<String, Object> initialSnapshot
    ) throws IOException {
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("text/event-stream;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-cache, no-transform");
        resp.setHeader("Pragma", "no-cache");
        resp.setHeader("X-Accel-Buffering", "no");

        AsyncContext asyncCtx = req.startAsync();
        asyncCtx.setTimeout(30L * 60L * 1000L);

        String subId = UUID.randomUUID().toString();
        Set<Integer> allowedSet = allowedPageIds == null ? Set.of() : new HashSet<>(allowedPageIds);
        Subscriber sub = new Subscriber(subId, asyncCtx, isAdmin, allowedSet, filterPageId);
        subscribers.put(subId, sub);

        asyncCtx.addListener(new AsyncListener() {
            @Override
            public void onComplete(AsyncEvent event) {
                subscribers.remove(subId);
            }

            @Override
            public void onTimeout(AsyncEvent event) {
                removeSubscriber(subId, true);
            }

            @Override
            public void onError(AsyncEvent event) {
                removeSubscriber(subId, true);
            }

            @Override
            public void onStartAsync(AsyncEvent event) {
                // No-op
            }
        });

        writeEvent(sub, "snapshot", initialSnapshot != null ? initialSnapshot : Map.of("ok", true));
        return subId;
    }

    public void publishTelemetry(
            int clientId,
            String clientName,
            String eventType,
            String detailLabel,
            String deviceType,
            String browser,
            String utmSource,
            String sectionId,
            int maxScrollPct,
            int engagedSeconds
    ) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("kind", "telemetry");
        payload.put("time", TIME_FMT.format(LocalTime.now(VN_ZONE)));
        payload.put("clientId", clientId);
        payload.put("clientName", clientName != null ? clientName : ("Page #" + clientId));
        payload.put("eventType", eventType);
        payload.put("detailLabel", detailLabel);
        payload.put("deviceType", deviceType);
        payload.put("browser", browser);
        payload.put("utmSource", utmSource != null ? utmSource : "Direct");
        payload.put("sectionId", sectionId);
        payload.put("maxScrollPct", maxScrollPct);
        payload.put("engagedSeconds", engagedSeconds);
        broadcast(clientId, "telemetry", payload);
    }

    public void publishLead(
            int clientId,
            String clientName,
            String fullName,
            String phone,
            String utmSource,
            String note
    ) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("kind", "lead");
        payload.put("time", TIME_FMT.format(LocalTime.now(VN_ZONE)));
        payload.put("clientId", clientId);
        payload.put("clientName", clientName != null ? clientName : ("Page #" + clientId));
        payload.put("fullName", fullName);
        payload.put("phone", phone);
        payload.put("utmSource", utmSource != null ? utmSource : "Direct");
        payload.put("note", note);
        broadcast(clientId, "lead", payload);
    }

    public void publishDashboardMutated(int clientId, String reason) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("kind", "mutated");
        payload.put("time", TIME_FMT.format(LocalTime.now(VN_ZONE)));
        payload.put("clientId", clientId);
        payload.put("reason", reason);
        broadcast(clientId, "mutated", payload);
    }

    public int getSubscriberCount() {
        return subscribers.size();
    }

    private void broadcast(int clientId, String eventName, Map<String, Object> payload) {
        if (subscribers.isEmpty()) {
            return;
        }
        String serialized = formatSseFrame(eventName, payload);
        for (Subscriber sub : subscribers.values()) {
            if (sub.canReceive(clientId)) {
                writeRawFrame(sub, serialized);
            }
        }
    }

    private void sendHeartbeats() {
        if (subscribers.isEmpty()) {
            return;
        }
        for (Subscriber sub : subscribers.values()) {
            writeRawFrame(sub, ": ping\n\n");
        }
    }

    private void writeEvent(Subscriber sub, String eventName, Object data) {
        writeRawFrame(sub, formatSseFrame(eventName, data));
    }

    private static String formatSseFrame(String eventName, Object data) {
        return "event: " + eventName + "\ndata: " + GSON.toJson(data) + "\n\n";
    }

    private void writeRawFrame(Subscriber sub, String frame) {
        synchronized (sub.writeLock) {
            if (sub.closed) {
                return;
            }
            try {
                PrintWriter writer = sub.asyncCtx.getResponse().getWriter();
                writer.write(frame);
                writer.flush();
                if (writer.checkError()) {
                    removeSubscriber(sub.id, true);
                }
            } catch (Exception ex) {
                LOGGER.debug("Closing disconnected SSE subscriber {}", sub.id);
                removeSubscriber(sub.id, true);
            }
        }
    }

    private void removeSubscriber(String subId, boolean completeAsync) {
        Subscriber removed = subscribers.remove(subId);
        if (removed != null) {
            removed.closed = true;
            if (completeAsync) {
                try {
                    removed.asyncCtx.complete();
                } catch (Exception ignored) {
                    // Already completed
                }
            }
        }
    }

    private static final class Subscriber {
        final String id;
        final AsyncContext asyncCtx;
        final boolean isAdmin;
        final Set<Integer> allowedPageIds;
        final Integer filterPageId;
        final Object writeLock = new Object();
        volatile boolean closed = false;

        Subscriber(
                String id,
                AsyncContext asyncCtx,
                boolean isAdmin,
                Set<Integer> allowedPageIds,
                Integer filterPageId
        ) {
            this.id = id;
            this.asyncCtx = asyncCtx;
            this.isAdmin = isAdmin;
            this.allowedPageIds = allowedPageIds;
            this.filterPageId = filterPageId;
        }

        boolean canReceive(int clientId) {
            return isAuthorizedForClient(isAdmin, allowedPageIds, filterPageId, clientId);
        }
    }

    public static boolean isAuthorizedForClient(
            boolean isAdmin,
            Set<Integer> allowedPageIds,
            Integer filterPageId,
            int clientId
    ) {
        if (!isAdmin && (allowedPageIds == null || !allowedPageIds.contains(clientId))) {
            return false;
        }
        return filterPageId == null || filterPageId.equals(clientId);
    }
}
