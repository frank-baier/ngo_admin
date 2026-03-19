package com.ugandakinderhilfe.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BenutzerResponse {

    private Long id;
    private String email;
    private String vorname;
    private String nachname;
    private String rolle;
    private boolean aktiv;
}
