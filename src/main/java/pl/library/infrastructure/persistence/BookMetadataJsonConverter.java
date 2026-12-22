package pl.library.infrastructure.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import pl.library.domain.BookMetadata;
import tools.jackson.databind.json.JsonMapper;

/**
 * Serialized LOB: stores the whole BookMetadata object graph as one JSON text column.
 * autoApply = true means every BookMetadata attribute uses this converter,
 * so the domain class needs no reference to the infrastructure.
 */
@Converter(autoApply = true)
public class BookMetadataJsonConverter implements AttributeConverter<BookMetadata, String> {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Override
    public String convertToDatabaseColumn(BookMetadata metadata) {
        return metadata == null ? null : JSON.writeValueAsString(metadata);
    }

    @Override
    public BookMetadata convertToEntityAttribute(String json) {
        return json == null ? null : JSON.readValue(json, BookMetadata.class);
    }
}