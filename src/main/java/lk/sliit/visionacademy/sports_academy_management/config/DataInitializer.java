package lk.sliit.visionacademy.sports_academy_management.config;
import lk.sliit.visionacademy.sports_academy_management.entity.*;
import lk.sliit.visionacademy.sports_academy_management.repository.UserAccountRepository;
import lk.sliit.visionacademy.sports_academy_management.service.PasswordService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
@Configuration
public class DataInitializer {
 @Bean CommandLineRunner seed(UserAccountRepository repo,PasswordService passwords,
         @Value("${academy.bootstrap.admin.username:}") String username,
         @Value("${academy.bootstrap.admin.password:}") String password){return args->{
  if (!StringUtils.hasText(username) && !StringUtils.hasText(password)) return;
  if (!StringUtils.hasText(username) || !StringUtils.hasText(password))
   throw new IllegalStateException("Set both BOOTSTRAP_ADMIN_USERNAME and BOOTSTRAP_ADMIN_PASSWORD, or leave both unset.");
  if (password.length() < 12)
   throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD must contain at least 12 characters.");
  if(repo.findByUsername(username).isEmpty()){
   UserAccount a=new UserAccount();a.setUsername(username);a.setPasswordHash(passwords.encode(password));a.setRole(Role.ADMIN);a.setStatus(AccountStatus.ACTIVE);repo.save(a);
  }
 };}
}
