package superapp.superappobjects;

import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.AttributeConverter;

public class ConverterMaplocationAndString implements AttributeConverter<Map<String, Double>, String> {
	private ObjectMapper jackson;

	public ConverterMaplocationAndString(ObjectMapper jackson) {
		this.jackson = jackson;
	}

	@Override
	public String convertToDatabaseColumn(Map<String, Double> attribute) {
		try {
			return this.jackson.writeValueAsString(attribute);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public Map<String, Double> convertToEntityAttribute(String dbData) {
		try {
			return this.jackson
				.readValue(dbData, Map.class);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
