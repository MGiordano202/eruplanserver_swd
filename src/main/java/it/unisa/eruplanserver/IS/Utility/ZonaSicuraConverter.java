package it.unisa.eruplanserver.IS.Utility;

// Jackson 3 (Spring Boot 4): package tools.jackson, eccezioni non controllate (JacksonException)
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import it.unisa.eruplanserver.IS.Entity.GPE.ZonaSicura;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ZonaSicuraConverter implements AttributeConverter<ZonaSicura, String> {

    // ObjectMapper è thread-safe, possiamo usarlo statico o di istanza
    // Impostazioni di Jackson 2: il JSON salvato nel database mantiene lo stesso formato
    private final ObjectMapper objectMapper = JsonMapper.builderWithJackson2Defaults().build();

    @Override
    public String convertToDatabaseColumn(ZonaSicura attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (JacksonException e) {
            // In produzione potresti voler loggare l'errore invece di lanciare RuntimeException
            throw new RuntimeException("Errore durante la serializzazione JSON di ZonaSicura", e);
        }
    }

    @Override
    public ZonaSicura convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(dbData, ZonaSicura.class);
        } catch (JacksonException e) {
            throw new RuntimeException("Errore durante la deserializzazione JSON di ZonaSicura", e);
        }
    }
}