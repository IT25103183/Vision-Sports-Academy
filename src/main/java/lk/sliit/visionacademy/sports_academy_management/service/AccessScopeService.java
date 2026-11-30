package lk.sliit.visionacademy.sports_academy_management.service;

import lk.sliit.visionacademy.sports_academy_management.entity.Coach;
import lk.sliit.visionacademy.sports_academy_management.entity.Player;
import lk.sliit.visionacademy.sports_academy_management.model.TrainingSession;
import lk.sliit.visionacademy.sports_academy_management.repository.CoachRepository;
import lk.sliit.visionacademy.sports_academy_management.repository.PlayerRepository;
import lk.sliit.visionacademy.sports_academy_management.repository.TrainingSessionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class AccessScopeService {
    private final PlayerRepository players;
    private final CoachRepository coaches;
    private final TrainingSessionRepository sessions;

    public AccessScopeService(PlayerRepository players, CoachRepository coaches,
                              TrainingSessionRepository sessions) {
        this.players = players;
        this.coaches = coaches;
        this.sessions = sessions;
    }

    public List<Player> playersFor(String role, String username) {
        return switch (role) {
            case "ADMIN" -> players.findAll();
            case "COACH" -> coaches.findByUserAccount_Username(username)
                    .map(coach -> {
                        if (coach.getAssignedGroup() == null || coach.getAssignedGroup().isBlank()) return List.<Player>of();
                        return players.findByAgeGroupIgnoreCase(coach.getAssignedGroup());
                    }).orElseGet(List::of);
            case "PARENT" -> players.findByParent_UserAccount_Username(username);
            case "PLAYER" -> players.findByUserAccount_Username(username);
            default -> List.of();
        };
    }

    public List<Long> playerIdsFor(String role, String username) {
        return playersFor(role, username).stream().map(Player::getId).toList();
    }

    public boolean canAccessPlayer(String role, String username, Long playerId) {
        if ("ADMIN".equals(role)) return true;
        return playerIdsFor(role, username).contains(playerId);
    }

    public List<TrainingSession> sessionsFor(String role, String username) {
        if ("ADMIN".equals(role)) return sessions.findAll();
        if ("COACH".equals(role)) {
            Coach coach = coaches.findByUserAccount_Username(username).orElse(null);
            if (coach == null) return List.of();
            List<TrainingSession> result = new java.util.ArrayList<>();
            if (coach.getFullName() != null && !coach.getFullName().isBlank())
                result.addAll(sessions.findByCoachIgnoreCase(coach.getFullName()));
            if (coach.getAssignedGroup() != null && !coach.getAssignedGroup().isBlank())
                sessions.findByPlayerGroupIgnoreCase(coach.getAssignedGroup()).stream()
                        .filter(s -> result.stream().noneMatch(existing -> Objects.equals(existing.getId(), s.getId())))
                        .forEach(result::add);
            return result;
        }
        List<String> groups = playersFor(role, username).stream()
                .map(Player::getAgeGroup).filter(Objects::nonNull).distinct().toList();
        return groups.stream().flatMap(group -> sessions.findByPlayerGroupIgnoreCase(group).stream())
                .collect(java.util.stream.Collectors.collectingAndThen(
                        java.util.stream.Collectors.toMap(TrainingSession::getId, s -> s, (first, ignored) -> first),
                        map -> List.copyOf(map.values())));
    }

    public boolean canAccessSession(String role, String username, Long sessionId) {
        if ("ADMIN".equals(role)) return true;
        return sessionsFor(role, username).stream().anyMatch(s -> Objects.equals(s.getId(), sessionId));
    }

    public boolean canManageSession(String role, String username, Long sessionId) {
        if ("ADMIN".equals(role)) return true;
        Coach coach = "COACH".equals(role) ? coachFor(username) : null;
        TrainingSession session = sessions.findById(sessionId).orElse(null);
        return coach != null && session != null && coach.getFullName() != null
                && coach.getFullName().equalsIgnoreCase(session.getCoach());
    }

    public List<Long> sessionIdsFor(String role, String username) {
        return sessionsFor(role, username).stream().map(TrainingSession::getId).toList();
    }

    public boolean canAccessAttendanceOrPerformance(String role, String username, Long playerId, Long sessionId) {
        return canAccessPlayer(role, username, playerId) && canAccessSession(role, username, sessionId);
    }

    public Coach coachFor(String username) {
        return coaches.findByUserAccount_Username(username).orElse(null);
    }
}
