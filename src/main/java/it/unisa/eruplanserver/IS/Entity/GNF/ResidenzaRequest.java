package it.unisa.eruplanserver.IS.Entity.GNF;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Indirizzo di una residenza inviato dal client (RF-GNF.23).
 * Non contiene id e nucleo: li decide il server, così il client non può
 * indicare la residenza di un altro nucleo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResidenzaRequest {
    private String viaPiazza;
    private String civico;
    private String comune;
    private String cap;
    private String provincia;
    private String regione;
    private String paese;

    /** Nuova entity con i soli dati dell'indirizzo, senza id né nucleo. */
    public ResidenzaEntity toEntity() {
        return ResidenzaEntity.builder()
                .viaPiazza(viaPiazza)
                .civico(civico)
                .comune(comune)
                .cap(cap)
                .provincia(provincia)
                .regione(regione)
                .paese(paese)
                .build();
    }
}
