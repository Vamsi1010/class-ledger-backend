package portal;

import jakarta.persistence.*;

@Entity
public class Teacher {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false, unique=true, length=32) String username;
    @Column(nullable=false) String passwordHash;
}
