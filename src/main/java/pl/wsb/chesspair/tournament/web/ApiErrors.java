package pl.wsb.chesspair.tournament.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.wsb.chesspair.tournament.application.PlayerAlreadyRegisteredException;

@RestControllerAdvice
public class ApiErrors {

    @ExceptionHandler(PlayerAlreadyRegisteredException.class)
    public ProblemDetail alreadyRegistered(PlayerAlreadyRegisteredException e) {
        return problem(HttpStatus.CONFLICT, "Gracz już zapisany", e);
    }

    private static ProblemDetail problem(HttpStatus status, String title, RuntimeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setTitle(title);
        return problem;
    }
}
