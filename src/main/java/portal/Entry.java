package portal;
import jakarta.persistence.*;

@Entity
@Table(name="teacher_entries",uniqueConstraints=@UniqueConstraint(columnNames={"student_id","category","label"}))
public class Entry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="student_id") Student student;
    String category;
    String label;
    int points;
    int maximum;
}
