package lk.sliit.visionacademy.sports_academy_management.service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class PasswordService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public String encode(String raw){
        if (raw == null || raw.length() < 12)
            throw new IllegalArgumentException("Passwords must contain at least 12 characters.");
        return encoder.encode(raw);
    }
    public boolean matches(String raw,String encoded){ return encoder.matches(raw,encoded); }
}
