package portal;
import jakarta.persistence.*;

@Entity
@Table(name="teacher_batches",uniqueConstraints=@UniqueConstraint(columnNames={"teacher_id","name"}))
public class Batch {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="teacher_id") Teacher teacher;
    @Column(nullable=false) String name;
}
