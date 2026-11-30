package lk.sliit.visionacademy.sports_academy_management.controller;

import jakarta.servlet.http.HttpSession;
import lk.sliit.visionacademy.sports_academy_management.model.Performance;
import lk.sliit.visionacademy.sports_academy_management.service.AccessScopeService;
import lk.sliit.visionacademy.sports_academy_management.service.PerformanceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performances")
public class PerformanceController {
    private final PerformanceService service;
    private final AccessScopeService access;

    public PerformanceController(PerformanceService service, AccessScopeService access) {
        this.service = service;
        this.access = access;
    }

    @GetMapping
    public ResponseEntity<List<Performance>> getAllPerformances(HttpSession session) {
        String role = role(session), username = username(session);
        if ("ADMIN".equals(role)) return ResponseEntity.ok(service.getAllPerformances());
        if ("COACH".equals(role)) return ResponseEntity.ok(service.getSessionPerformances(access.sessionIdsFor(role, username)));
        return ResponseEntity.ok(service.getPlayerPerformances(access.playerIdsFor(role, username)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Performance> getPerformanceById(@PathVariable Long id, HttpSession session) {
        String role = role(session), username = username(session);
        return service.getPerformanceById(id)
                .filter(p -> access.canAccessAttendanceOrPerformance(role, username, p.getPlayerId(), p.getSessionId()))
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/player/{playerId}")
    public ResponseEntity<List<Performance>> getPlayerPerformances(@PathVariable Long playerId, HttpSession session) {
        if (!access.canAccessPlayer(role(session), username(session), playerId)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(service.getPlayerPerformances(playerId));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<Performance>> getSessionPerformances(@PathVariable Long sessionId, HttpSession session) {
        String role = role(session), username = username(session);
        if (!access.canAccessSession(role, username, sessionId)) return ResponseEntity.notFound().build();
        List<Performance> records = service.getSessionPerformances(sessionId);
        if ("PARENT".equals(role) || "PLAYER".equals(role)) {
            List<Long> ids = access.playerIdsFor(role, username);
            records = records.stream().filter(p -> ids.contains(p.getPlayerId())).toList();
        }
        return ResponseEntity.ok(records);
    }

    @PostMapping
    public ResponseEntity<?> createPerformance(@RequestBody Performance performance, HttpSession session) {
        if (!canManage(performance, session)) return ResponseEntity.status(403).body("You may only assess players in your assigned group and sessions.");
        try { return ResponseEntity.status(HttpStatus.CREATED).body(service.savePerformance(performance)); }
        catch (RuntimeException e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePerformance(@PathVariable Long id, @RequestBody Performance performance, HttpSession session) {
        if (!canManage(performance, session)) return ResponseEntity.status(403).body("You may only assess players in your assigned group and sessions.");
        if (service.getPerformanceById(id).filter(p -> access.canAccessAttendanceOrPerformance(role(session), username(session), p.getPlayerId(), p.getSessionId())).isEmpty())
            return ResponseEntity.notFound().build();
        try { return ResponseEntity.ok(service.updatePerformance(id, performance)); }
        catch (RuntimeException e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePerformance(@PathVariable Long id, HttpSession session) {
        if (service.getPerformanceById(id).filter(p -> access.canAccessAttendanceOrPerformance(role(session), username(session), p.getPlayerId(), p.getSessionId())).isEmpty())
            return ResponseEntity.notFound().build();
        try { service.deletePerformance(id); return ResponseEntity.noContent().build(); }
        catch (RuntimeException e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }

    private boolean canManage(Performance p, HttpSession session) {
        if (p == null || p.getPlayerId() == null || p.getSessionId() == null) return false;
        String role = role(session), username = username(session);
        if ("ADMIN".equals(role)) return true;
        return "COACH".equals(role) && access.canAccessAttendanceOrPerformance(role, username, p.getPlayerId(), p.getSessionId());
    }

    private String role(HttpSession session) { return String.valueOf(session.getAttribute("role")); }
    private String username(HttpSession session) { return String.valueOf(session.getAttribute("user")); }
}
