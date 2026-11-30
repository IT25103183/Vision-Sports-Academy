package lk.sliit.visionacademy.sports_academy_management.controller;

import jakarta.servlet.http.HttpSession;
import lk.sliit.visionacademy.sports_academy_management.model.Attendance;
import lk.sliit.visionacademy.sports_academy_management.service.AccessScopeService;
import lk.sliit.visionacademy.sports_academy_management.service.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceService service;
    private final AccessScopeService access;

    public AttendanceController(AttendanceService service, AccessScopeService access) {
        this.service = service;
        this.access = access;
    }

    @GetMapping
    public List<Attendance> getAllAttendance(HttpSession session) {
        String role = role(session), username = username(session);
        if ("ADMIN".equals(role)) return service.getAllAttendance();
        if ("COACH".equals(role)) return service.getAttendanceForSessions(access.sessionIdsFor(role, username));
        return service.getAttendanceForPlayers(access.playerIdsFor(role, username));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Attendance> getAttendanceById(@PathVariable Long id, HttpSession session) {
        String role = role(session), username = username(session);
        return service.getAttendanceById(id)
                .filter(a -> access.canAccessAttendanceOrPerformance(role, username, a.getPlayerId(), a.getSessionId()))
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<Attendance>> getAttendanceBySession(@PathVariable Long sessionId, HttpSession session) {
        String role = role(session), username = username(session);
        if (!access.canAccessSession(role, username, sessionId)) return ResponseEntity.notFound().build();
        List<Attendance> records = service.getAttendanceBySessionId(sessionId);
        if ("PARENT".equals(role) || "PLAYER".equals(role)) {
            List<Long> ids = access.playerIdsFor(role, username);
            records = records.stream().filter(a -> ids.contains(a.getPlayerId())).toList();
        }
        return ResponseEntity.ok(records);
    }

    @GetMapping("/player/{playerId}")
    public ResponseEntity<List<Attendance>> getAttendanceByPlayer(@PathVariable Long playerId, HttpSession session) {
        if (!access.canAccessPlayer(role(session), username(session), playerId)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(service.getAttendanceByPlayerId(playerId));
    }

    @PostMapping
    public ResponseEntity<?> createAttendance(@RequestBody Attendance attendance, HttpSession session) {
        if (!canManage(attendance, session)) return ResponseEntity.status(403).body("You may only record attendance for your assigned players and sessions.");
        if ("COACH".equals(role(session))) attendance.setMarkedBy(username(session));
        return ResponseEntity.ok(service.saveAttendance(attendance));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAttendance(@PathVariable Long id, @RequestBody Attendance incoming, HttpSession session) {
        Attendance existing = service.getAttendanceById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();
        if (!canManage(incoming, session)
                || !access.canAccessAttendanceOrPerformance(role(session), username(session), existing.getPlayerId(), existing.getSessionId()))
            return ResponseEntity.status(403).body("You may only update attendance for your assigned players and sessions.");
        existing.setSessionId(incoming.getSessionId());
        existing.setPlayerId(incoming.getPlayerId());
        existing.setStatus(incoming.getStatus());
        existing.setRemarks(incoming.getRemarks());
        if ("COACH".equals(role(session))) existing.setMarkedBy(username(session));
        else existing.setMarkedBy(incoming.getMarkedBy());
        return ResponseEntity.ok(service.saveAttendance(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttendance(@PathVariable Long id, HttpSession session) {
        Attendance existing = service.getAttendanceById(id).orElse(null);
        if (existing == null || !access.canAccessAttendanceOrPerformance(role(session), username(session), existing.getPlayerId(), existing.getSessionId()))
            return ResponseEntity.notFound().build();
        service.deleteAttendance(id);
        return ResponseEntity.noContent().build();
    }

    private boolean canManage(Attendance attendance, HttpSession session) {
        if (attendance == null || attendance.getPlayerId() == null || attendance.getSessionId() == null) return false;
        String role = role(session);
        if ("ADMIN".equals(role)) return true;
        return "COACH".equals(role) && access.canAccessAttendanceOrPerformance(role, username(session), attendance.getPlayerId(), attendance.getSessionId());
    }

    private String role(HttpSession session) { return String.valueOf(session.getAttribute("role")); }
    private String username(HttpSession session) { return String.valueOf(session.getAttribute("user")); }
}
