package portal;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import static portal.Dto.*;
import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class Api {
    private final RegisterService service;
    public Api(RegisterService service) {this.service=service;}

    @GetMapping public List<Group> list(){return service.list();}
    @PostMapping public Group create(@Valid @RequestBody Name body){return service.create(body);}
    @PutMapping("/{id}") public void rename(@PathVariable long id,@Valid @RequestBody Name body){service.rename(id,body);}
    @PostMapping("/{id}/students") public void enrol(@PathVariable long id,@Valid @RequestBody Enrol body){service.enrol(id,body);}
    @PutMapping("/{id}/sheet") public void save(@PathVariable long id,@Valid @RequestBody Sheet body){service.save(id,body);}
    @GetMapping("/{id}/report") public Report report(@PathVariable long id){return service.report(id);}
}
