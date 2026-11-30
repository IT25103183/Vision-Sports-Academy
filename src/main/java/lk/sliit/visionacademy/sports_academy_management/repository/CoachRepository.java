package lk.sliit.visionacademy.sports_academy_management.repository;
import lk.sliit.visionacademy.sports_academy_management.entity.Coach;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CoachRepository extends JpaRepository<Coach,Long>{
 Optional<Coach> findByUserAccount_Username(String username);
}
