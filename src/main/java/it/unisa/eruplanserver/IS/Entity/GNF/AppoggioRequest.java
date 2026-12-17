package it.unisa.eruplanserver.IS.Entity.GNF;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Indirizzo di un appoggio inviato dal client (RF-GNF.09).
 * Non contiene id e nucleo: li decide il server, così il client non può
 * sovrascrivere l'appoggio di un altro nucleo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppoggioRequest {
    private String viaPiazza;
    private String civico;
    private String comune;
    private String cap;
    private String provincia;
    private String regione;
    private String paese;

    /** Nuova entity con i soli dati dell'indirizzo, senza id né nucleo. */
    public AppoggioEntity toEntity() {
        return AppoggioEntity.builder()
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
