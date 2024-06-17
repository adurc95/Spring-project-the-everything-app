package superapp.superappobjects;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.AttributeConverter;

public class ConverterMaplocationAndString implements AttributeConverter<Double[], String> {
	private ObjectMapper jackson;

	public ConverterMaplocationAndString(ObjectMapper jackson) {
		this.jackson = jackson;
	}

	@Override
	public String convertToDatabaseColumn(Double[] attribute) {
		try {
			return this.jackson.writeValueAsString(attribute);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public Double[] convertToEntityAttribute(String dbData) {
		try {
			return this.jackson
				.readValue(dbData, Double[].class);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
