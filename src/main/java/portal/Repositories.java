package portal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface Batches extends JpaRepository<Batch,Long> {
    List<Batch> findByTeacherIdOrderByIdAsc(Long teacherId);
    java.util.Optional<Batch> findByIdAndTeacherId(Long id,Long teacherId);
}
interface Students extends JpaRepository<Student,Long> {
    List<Student> findByBatchIdOrderByRoll(Long id);
}
interface Entries extends JpaRepository<Entry,Long> {
    List<Entry> findByStudentBatchId(Long id);
}
interface Teachers extends JpaRepository<Teacher,Long> {
    java.util.Optional<Teacher> findByUsername(String username);
}
