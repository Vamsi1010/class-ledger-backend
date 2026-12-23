package portal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.*;

@RestControllerAdvice
public class Errors {
    record Problem(String message) {}
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Problem missing(NoSuchElementException ex){return new Problem(ex.getMessage());}
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Problem duplicate(){return new Problem("That batch name or roll number is already in use.");}
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Problem invalid(IllegalArgumentException ex){return new Problem(ex.getMessage());}
    @ExceptionHandler({MethodArgumentNotValidException.class,HttpMessageNotReadableException.class,java.time.DateTimeException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Problem invalidInput(){return new Problem("Check the required fields, date, roll number and whole-number scores.");}
}
