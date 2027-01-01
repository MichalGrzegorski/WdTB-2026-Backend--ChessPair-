package pl.wsb.chesspair.tournament.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.wsb.chesspair.tournament.application.PlayerAlreadyRegisteredException;
import pl.wsb.chesspair.tournament.application.ResourceNotFoundException;
import pl.wsb.chesspair.tournament.application.InvalidStatusChangeException;

@RestControllerAdvice
public class ApiErrors {

    @ExceptionHandler(PlayerAlreadyRegisteredException.class)
    public ProblemDetail alreadyRegistered(PlayerAlreadyRegisteredException e) {
        return problem(HttpStatus.CONFLICT, "Gracz już zapisany", e);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail notFound(ResourceNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Nie znaleziono", e);
    }

    @ExceptionHandler(InvalidStatusChangeException.class)
    public ProblemDetail invalidStatusChange(InvalidStatusChangeException e) {
        return problem(HttpStatus.CONFLICT,"Niedozwolona zmiana statusu", e);
    }


    private static ProblemDetail problem(HttpStatus status, String title, RuntimeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setTitle(title);
        return problem;
    }
}
