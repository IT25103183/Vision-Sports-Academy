package lk.sliit.visionacademy.sports_academy_management.controller;

import jakarta.servlet.http.HttpSession;
import lk.sliit.visionacademy.sports_academy_management.entity.Coach;
import lk.sliit.visionacademy.sports_academy_management.model.TrainingSession;
import lk.sliit.visionacademy.sports_academy_management.service.AccessScopeService;
import lk.sliit.visionacademy.sports_academy_management.service.ServiceTrainingSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/training-sessions")
public class TrainingSessionController {
    private final ServiceTrainingSession service;
    private final AccessScopeService access;

    public TrainingSessionController(ServiceTrainingSession service, AccessScopeService access) {
        this.service = service;
        this.access = access;
    }

    @GetMapping
    public List<TrainingSession> getAllTrainingSessions(HttpSession session) {
        return access.sessionsFor(role(session), username(session));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainingSession> getTrainingSessionById(@PathVariable Long id, HttpSession session) {
        if (!access.canAccessSession(role(session), username(session), id)) return ResponseEntity.notFound().build();
        TrainingSession found = service.getTrainingSessionById(id);
        return found == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(found);
    }

    @PostMapping
    public ResponseEntity<?> createTrainingSession(@RequestBody TrainingSession trainingSession, HttpSession session) {
        if ("COACH".equals(role(session)) && !applyCoachScope(trainingSession, session))
            return ResponseEntity.status(403).body("A coach account must have an assigned age group before creating sessions.");
        return ResponseEntity.ok(service.saveTrainingSession(trainingSession));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTrainingSession(@PathVariable Long id, @RequestBody TrainingSession incoming, HttpSession session) {
        if (!access.canManageSession(role(session), username(session), id)) return ResponseEntity.status(403).body("You can only edit sessions assigned to your coach account.");
        incoming.setId(id);
        if ("COACH".equals(role(session)) && !applyCoachScope(incoming, session))
            return ResponseEntity.status(403).body("A coach account must have an assigned age group before editing sessions.");
        return ResponseEntity.ok(service.updateTrainingSession(incoming));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrainingSession(@PathVariable Long id, HttpSession session) {
        if (!access.canManageSession(role(session), username(session), id)) return ResponseEntity.notFound().build();
        service.deleteTrainingSession(id);
        return ResponseEntity.noContent().build();
    }

    private boolean applyCoachScope(TrainingSession session, HttpSession httpSession) {
        Coach coach = access.coachFor(username(httpSession));
        if (coach == null || coach.getAssignedGroup() == null || coach.getAssignedGroup().isBlank()) return false;
        session.setCoach(coach.getFullName());
        session.setPlayerGroup(coach.getAssignedGroup());
        return true;
    }

    private String role(HttpSession session) { return String.valueOf(session.getAttribute("role")); }
    private String username(HttpSession session) { return String.valueOf(session.getAttribute("user")); }
}
