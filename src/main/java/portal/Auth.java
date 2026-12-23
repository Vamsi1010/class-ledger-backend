package portal;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
public class Auth {
    record Login(String username,String password) {}
    record Access(String username,String token) {}
    record Session(long teacherId,Instant expires) {}
    private final Map<String,Session> sessions=new ConcurrentHashMap<>();
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(11);
    private final SecureRandom random=new SecureRandom();
    private final Teachers teachers;
    private final HttpServletRequest request;
    private final String fallback=encoder.encode(UUID.randomUUID().toString());

    public Auth(Teachers teachers,HttpServletRequest request) {
        this.teachers=teachers;
        this.request=request;
    }

    private String token() {
        String value=request.getHeader("Authorization");
        if(value==null || !value.startsWith("Bearer ")) throw new ResponseStatusException(UNAUTHORIZED);
        return value.substring(7);
    }

    Teacher teacher() {
        Session s=sessions.get(token());
        if(s==null || !Instant.now().isBefore(s.expires())) throw new ResponseStatusException(UNAUTHORIZED);
        return teachers.findById(s.teacherId()).orElseThrow(()->new ResponseStatusException(UNAUTHORIZED));
    }

    private Access issue(Teacher teacher) {
        Instant now=Instant.now();
        sessions.values().removeIf(s->!now.isBefore(s.expires()));
        byte[] bytes=new byte[32];
        random.nextBytes(bytes);
        String value=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(value,new Session(teacher.id,now.plusSeconds(14400)));
        return new Access(teacher.username,value);
    }

    private String validate(Login login) {
        String user=Objects.toString(login.username(),"").trim().toLowerCase(Locale.ROOT);
        String password=Objects.toString(login.password(),"");
        if(!user.matches("[a-z0-9_]{3,32}") || password.isBlank() || password.length()<10 ||
                password.getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(BAD_REQUEST);
        return user;
    }

    @PostMapping("/api/auth/register")
    public Access register(@RequestBody Login login) {
        Teacher t=new Teacher();
        t.username=validate(login);
        t.passwordHash=encoder.encode(login.password());
        try {return issue(teachers.saveAndFlush(t));}
        catch(DataIntegrityViolationException ex){throw new ResponseStatusException(CONFLICT);}
    }

    @PostMapping("/api/auth/login")
    public Access login(@RequestBody Login login) {
        Teacher t=teachers.findByUsername(validate(login)).orElse(null);
        if(!encoder.matches(login.password(),t==null?fallback:t.passwordHash) || t==null)
            throw new ResponseStatusException(UNAUTHORIZED);
        return issue(t);
    }

    @PostMapping("/api/auth/logout")
    public void logout() {sessions.remove(token());}

    @GetMapping("/health")
    public String health(){return "ok";}
}
