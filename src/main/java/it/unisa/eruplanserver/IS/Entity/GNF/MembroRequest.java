package it.unisa.eruplanserver.IS.Entity.GNF;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dati di un membro inviati dal client (RF-GNF.03).
 * Non contiene id e nucleo: li decide il server, così il client non può
 * sovrascrivere un membro esistente o assegnarlo a un altro nucleo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MembroRequest {
    private String nome;
    private String cognome;
    private String codiceFiscale;
    private String dataDiNascita;
    private String sesso;
    private Boolean assistenza;
    private Boolean minorenne;

    /** Nuovo membro, senza id né nucleo. */
    public MembroEntity toEntity() {
        return MembroEntity.builder()
                .nome(nome)
                .cognome(cognome)
                .codiceFiscale(codiceFiscale)
                .dataDiNascita(dataDiNascita)
                .sesso(sesso)
                .assistenza(assistenza)
                .minorenne(minorenne)
                .build();
    }
}
