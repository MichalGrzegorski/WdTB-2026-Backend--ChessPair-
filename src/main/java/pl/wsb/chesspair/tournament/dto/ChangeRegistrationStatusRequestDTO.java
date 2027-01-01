package pl.wsb.chesspair.tournament.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class ChangeRegistrationStatusRequestDTO {

    @NotNull
    @Pattern(regexp = "CONFIRMED|CANCELLED")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
