package portal;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static portal.Dto.*;

@Service
@Transactional
public class RegisterService {
    private final Batches batches;
    private final Students students;
    private final Entries entries;

    private final Auth auth;

    public RegisterService(Auth auth,Batches batches,Students students,Entries entries) {
        this.auth=auth;
        this.batches=batches;
        this.students=students;
        this.entries=entries;
    }

    Batch batch(long id) {
        return batches.findByIdAndTeacherId(id,auth.teacher().id).orElseThrow(()->new NoSuchElementException("Batch not found."));
    }

    public List<Group> list() {
        return batches.findByTeacherIdOrderByIdAsc(auth.teacher().id).stream().map(b->new Group(b.id,b.name)).toList();
    }

    public Group create(Name dto) {
        Batch b=new Batch();
        b.teacher=auth.teacher();
        b.name=dto.name().strip();
        batches.save(b);
        return new Group(b.id,b.name);
    }

    public void rename(long id,Name dto) {
        batch(id).name=dto.name().strip();
    }

    public void enrol(long id,Enrol dto) {
        Student s=new Student();
        s.batch=batch(id);
        s.name=dto.name().strip();
        s.roll=dto.roll().toUpperCase(Locale.ROOT);
        students.save(s);
    }

    public void save(long id,Sheet sheet) {
        batch(id);
        String label=sheet.label().strip().toUpperCase(Locale.ROOT);
        if (sheet.category().equals("attendance")) {
            LocalDate day=LocalDate.parse(label);
            if (day.isAfter(LocalDate.now(ZoneId.of("Asia/Kolkata"))) || sheet.maximum()!=1)
                throw new IllegalArgumentException("Choose today or a past date. Attendance uses 0 or 1.");
        }
        Map<Long,Student> roster=students.findByBatchIdOrderByRoll(id).stream()
            .collect(Collectors.toMap(s->s.id,s->s));
        Map<Long,Entry> previous=new HashMap<>();
        for (Entry e:entries.findByStudentBatchId(id))
            if(e.category.equals(sheet.category()) && e.label.equals(label)) previous.put(e.student.id,e);

        // A sheet replaces one date or assessment. A blank cell removes that observation.
        for (Cell cell:sheet.rows()) {
            Student student=roster.remove(cell.studentId());
            if(student==null) throw new IllegalArgumentException("Unknown or duplicate student.");
            Entry e=previous.get(student.id);
            if(cell.points()==null) {
                if(e!=null) entries.delete(e);
                continue;
            }
            if(cell.points()>sheet.maximum()) throw new IllegalArgumentException("Score exceeds maximum.");
            if(e==null) e=new Entry();
            e.student=student;
            e.label=label;
            e.category=sheet.category();
            e.points=cell.points();
            e.maximum=sheet.maximum();
            entries.save(e);
        }
        if(!roster.isEmpty()) throw new IllegalArgumentException("Roster changed. Refresh and try again.");
    }

    @Transactional(readOnly=true)
    public Report report(long id) {
        batch(id);
        var details=entries.findByStudentBatchId(id).stream()
            .map(e->new Detail(e.student.id,e.category,e.label,e.points,e.maximum)).toList();
        var byStudent=details.stream().collect(Collectors.groupingBy(Detail::studentId));
        var rows=new ArrayList<Summary>();
        for(Student student:students.findByBatchIdOrderByRoll(id)) {
            int present=0, sessions=0;
            long earned=0,possible=0;
            for(Detail e:byStudent.getOrDefault(student.id,List.of())) {
                if(e.category().equals("attendance")) {present+=e.points(); sessions++;}
                else {earned+=e.points(); possible+=e.maximum();}
            }
            rows.add(new Summary(student.id,student.roll,student.name,present,sessions,earned,possible));
        }
        return new Report(rows,details);
    }
}
