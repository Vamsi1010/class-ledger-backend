package portal;
import java.util.List;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

public class Dto {
    public record Name(@NotBlank @Size(max=70) String name) {}
    public record Enrol(@NotBlank @Size(max=70) String name,
        @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,24}") String roll) {}
    public record Group(long id,String name) {}
    public record Cell(@NotNull Long studentId, @PositiveOrZero Integer points) {}
    public record Sheet(@Pattern(regexp="attendance|marks") @NotNull String category,
        @NotBlank @Size(max=60) String label, @NotNull @Min(1) @Max(10000) Integer maximum,
        @NotEmpty List<@NotNull @Valid Cell> rows) {}
    public record Detail(long studentId,String category,String label,int points,int maximum) {}
    public record Summary(long id,String roll,String name,int present,int sessions,long earned,long possible) {}
    public record Report(List<Summary> students,List<Detail> entries) {}
}
