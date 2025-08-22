package com.patient.service.impl;

import com.patient.exception.BusinessException;
import com.patient.model.ExternalPatient;
import jakarta.persistence.criteria.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import jakarta.persistence.criteria.Expression;

/**
 * The {@code ExternalPatientSpecification} class provides utility methods to build
 * a specification for querying {@code ExternalPatient} entities based on a set of
 * search criteria. The class also includes helper methods for date parsing to support
 * flexible format handling during the specification building process.
 */
@Slf4j
public class ExternalPatientSpecification {

	private static final String[] DATE_FORMATS = {
			"yyyy-MM-dd", // ISO format
			"yyyy-MM-dd'T'HH:mm:ss", // Full timestamp without timezone
			"yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", // ISO with milliseconds
			"MM/dd/yyyy",
			"dd/MM/yyyy", // Common European format
			"dd-MM-yyyy"
	};

	/**
	 * Builds a specification for querying ExternalPatient entities based on the given search criteria.
	 *
	 * @param searchCriteria a map containing the search criteria where keys represent the field names
	 *                       and values represent the search values. Specific handling is applied for
	 *                       fields like 'activeYn', 'suspendYn', and 'deceasedYn' which involve OR conditions.
	 *                       Other fields are processed with AND conditions. The values can include strings,
	 *                       numbers, booleans, or dates.
	 * @return a {@code Specification<ExternalPatient>} that represents the query predicates constructed from
	 * the provided search criteria.
	 */
	public static Specification<ExternalPatient> buildSpecification(Map<String, Object> searchCriteria) {
		return (root, query, criteriaBuilder) -> {
			if (searchCriteria == null || searchCriteria.isEmpty()) {
				log.info("No search criteria provided. Returning default specification.");
				return criteriaBuilder.conjunction();
			}

			List<Predicate> andPredicates = new ArrayList<>();
			List<Predicate> orPredicates = new ArrayList<>();

			log.info("Building specification for search criteria: {}", searchCriteria);

			andPredicates.add(criteriaBuilder.like(root.get("personId"), "LB%"));

			// Process search criteria
			searchCriteria.forEach((key, value) -> {
				if (key != null && value != null) {
					log.debug("Processing search key: '{}' with value: '{}'", key, value);

					if (key.equals("activeYn") || key.equals("suspendYn") || key.equals("deceasedYn")) {
						// Add OR conditions for these specific fields
						orPredicates.add(criteriaBuilder.equal(root.get(key), value));
						log.debug("Added OR predicate for field: '{}'", key);
					} else {
						// Add general conditions as AND
						if (value instanceof String && !((String) value).isEmpty()) {
							if (isDateString((String) value)) {
								String formattedDate = convertStringToDate((String) value);
								if (isDateString((String) formattedDate)) {
									Date parsedDate = parseDate((String) formattedDate);
									System.out.println("Date printed " + parsedDate);
									if (key.equals("dateOfBirth") && parsedDate != null && parsedDate.after(new Date())) {
										log.warn("Future date found for key: '{}', value: '{}'", key, value);
										throw new BusinessException("Invalid Input","Date of birth cannot be a future date.");
									}
									if (formattedDate != null) {
										Expression<String> dateAsString = criteriaBuilder.function("TO_CHAR",
												String.class, root.get(key), criteriaBuilder.literal("YYYY-MM-DD"));
										andPredicates
												.add(criteriaBuilder.like(dateAsString, "%" + formattedDate + "%"));
//                                      andPredicates.add(criteriaBuilder.equal(root.get(key), parsedDate));
										log.debug("Added date predicate for field: '{}' with value: '{}'", key,
												parsedDate);
									} else {
										log.warn("Invalid date format for key: '{}', value: '{}'", key, value);
									}
								} else {
									log.warn("Invalid date format for key: '{}', value: '{}'", key, value);
								}
							} else {
//                                andPredicates.add(criteriaBuilder.like(root.get(key), "%" + value + "%"));
								andPredicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get(key)),
										"%" + value.toString().toLowerCase() + "%"));
								log.debug("Added LIKE predicate for field: '{}' with value: '{}'", key, value);
							}
						} else if (value instanceof Number || value instanceof Boolean || value instanceof Date) {
							andPredicates.add(criteriaBuilder.equal(root.get(key), value));
							log.debug("Added EQUAL predicate for field: '{}' with value: '{}'", key, value);
						}
					}
				}
			});

			// Combine OR conditions with AND conditions
			if (!orPredicates.isEmpty()) {
				Predicate orPredicate = criteriaBuilder.or(orPredicates.toArray(new Predicate[0]));
				andPredicates.add(orPredicate);
				log.debug("Combined OR predicates with AND predicates.");
			}

			log.info("Final specification built with {} AND predicates and {} OR predicates.", andPredicates.size(),
					orPredicates.size());

			return criteriaBuilder.and(andPredicates.toArray(new Predicate[0]));
		};
	}

	/**
	 * Checks if a given string can be parsed as a valid date using predefined date formats.
	 *
	 * @param value the string to check for date parsing
	 * @return {@code true} if the string can be successfully parsed as a date using any of the
	 * available formats; {@code false} otherwise
	 */
	private static boolean isDateString(String value) {
		if (value == null || value.trim().isEmpty()) {
			return false;
		}
		for (String format : DATE_FORMATS) {
			if (tryParseDate(value, format) != null) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Attempts to parse a string into a date using predefined date formats.
	 *
	 * @param value the string representation of a date to be parsed
	 * @return the parsed {@code Date} if the string matches one of the formats;
	 * {@code null} if none of the formats apply or the parsing fails
	 */
	private static Date parseDate(String value) {
		if (value == null || value.trim().isEmpty()) {
			log.warn("Attempted to parse a null or empty date string.");
			return null;
		}
		for (String format : DATE_FORMATS) {
			Date date = tryParseDate(value, format);
			if (date != null) {
				return date;
			}
		}
		log.warn("Failed to parse date string: '{}'", value);
		return null;
	}

	/**
	 * Attempts to parse a string into a Date object using the specified date format.
	 *
	 * @param value  the string representation of a date to be parsed
	 * @param format the date format to use for parsing
	 * @return the parsed Date object if the string matches the specified format;
	 * {@code null} if parsing fails or the string does not match the format
	 */
	private static Date tryParseDate(String value, String format) {
		if (value == null || format == null) {
			log.warn("Null value or format passed for date parsing.");
			return null;
		}
		try {
			return new SimpleDateFormat(format).parse(value);
		} catch (ParseException e) {
			log.debug("Date parsing failed for value: '{}' with format: '{}'", value, format);
			return null;
		}
	}

	private static String convertStringToDate(String value) {
		try {
			SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy");
			Date parsedDate = inputFormat.parse(value);

			SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
			return outputFormat.format(parsedDate);
		} catch (ParseException e) {
			log.warn("Failed to convert string '{}' to date.", value);
			return null;
		}
	}
}