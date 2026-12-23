package portal;
import jakarta.persistence.*;

@Entity
@Table(name="teacher_students",uniqueConstraints=@UniqueConstraint(columnNames={"batch_id","roll"}))
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") Batch batch;
    @Column(nullable=false) String roll;
    @Column(nullable=false) String name;
}
