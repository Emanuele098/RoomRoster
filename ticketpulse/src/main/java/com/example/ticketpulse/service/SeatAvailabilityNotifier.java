package com.example.ticketpulse.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SeatAvailabilityNotifier {

    private final Map<Long, List<SseEmitter>> emittersPerEvento = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long eventId) {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);

        emittersPerEvento.computeIfAbsent(eventId, id -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> remove(eventId, emitter));
        emitter.onTimeout(() -> remove(eventId, emitter));
        emitter.onError(e -> remove(eventId, emitter));

        return emitter;
    }

    public void notify(Long eventId, Integer availableSeats) {
        List<SseEmitter> emitters = emittersPerEvento.get(eventId);
        if (emitters == null) return;

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("disponibilita")
                        .data(availableSeats));
            } catch (IOException e) {
                emitter.complete();
                remove(eventId, emitter);
            }
        }
    }

    private void remove(Long eventId, SseEmitter emitter) {
        List<SseEmitter> emitters = emittersPerEvento.get(eventId);
        if (emitters != null) {
            emitters.remove(emitter);
        }
    }
}
