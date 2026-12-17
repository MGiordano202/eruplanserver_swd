package it.unisa.eruplanserver.IS.Utility; // O il tuo package

// Jackson 3 (Spring Boot 4): package tools.jackson, eccezioni non controllate (JacksonException)
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import it.unisa.eruplanserver.IS.Entity.GPE.ZonaPericolo;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ZonaPericoloConverter implements AttributeConverter<ZonaPericolo, String> {

    // Impostazioni di Jackson 2: il JSON salvato nel database mantiene lo stesso formato
    private final ObjectMapper objectMapper = JsonMapper.builderWithJackson2Defaults().build();

    @Override
    public String convertToDatabaseColumn(ZonaPericolo attribute) {
        if (attribute == null) return null;
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (JacksonException e) {
            throw new RuntimeException("Errore serializzazione JSON ZonaPericolo", e);
        }
    }

    @Override
    public ZonaPericolo convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) return null;
        try {
            return objectMapper.readValue(dbData, ZonaPericolo.class);
        } catch (JacksonException e) {
            throw new RuntimeException("Errore deserializzazione JSON ZonaPericolo", e);
        }
    }
}