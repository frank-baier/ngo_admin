package com.ugandakinderhilfe.spender.dto;

import com.ugandakinderhilfe.spender.Spender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpenderRequest {

    private Spender.Anrede anrede;

    @NotBlank(message = "Vorname ist erforderlich")
    private String vorname;

    @NotBlank(message = "Nachname ist erforderlich")
    private String nachname;

    @Email(message = "Ungültige E-Mail-Adresse")
    private String email;

    private String telefon;
    private String strasse;
    private String hausnummer;
    private String plz;
    private String ort;
    private String land;
    private String bemerkungen;
}
