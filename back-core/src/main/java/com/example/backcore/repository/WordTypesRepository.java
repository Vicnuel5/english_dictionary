package com.example.backcore.repository;

import com.example.backcore.dto.WordTypeDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * JDBC access to the shared word-type catalogue.
 *
 * <p>Word types are not scoped to a user; they are shared by every dictionary
 * entry. Authorization for changing them is enforced by the security
 * configuration and the controller.
 */
@Repository
@RequiredArgsConstructor
public class WordTypesRepository {

	private final JdbcClient jdbcClient;

	/**
	 * Returns all word types ordered by name.
	 *
	 * @return every word type
	 */
	public List<WordTypeDTO> findAllWordTypes() {
		return jdbcClient.sql("""
				SELECT id, word_type
				FROM word_types
				ORDER BY word_type
				""")
				.query((rs, rowNum) -> new WordTypeDTO(
						rs.getShort("id"),
						rs.getString("word_type")))
				.list();
	}

	/**
	 * Inserts a word type.
	 *
	 * @param wordType name of the word type
	 */
	public void saveWordType(String wordType) {
		jdbcClient.sql("""
				INSERT INTO word_types (word_type)
				VALUES (:wordType)
				""")
				.param("wordType", wordType)
				.update();
	}

	/**
	 * Checks whether a word type exists.
	 *
	 * @param id word type identifier
	 * @return {@code true} when the word type exists
	 */
	public boolean existsWordType(short id) {
		return jdbcClient.sql("""
				SELECT EXISTS (SELECT 1 FROM word_types WHERE id = :id)
				""")
				.param("id", id)
				.query(Boolean.class)
				.single();
	}

	/**
	 * Checks whether another word type already uses the given name.
	 *
	 * <p>The comparison is case-insensitive and excludes the type identified by
	 * {@code excludedId}.
	 *
	 * @param wordType name to check
	 * @param excludedId id of the type being renamed
	 * @return {@code true} when another type uses the name
	 */
	public boolean existsWordTypeName(String wordType, short excludedId) {
		return jdbcClient.sql("""
				SELECT EXISTS (
					SELECT 1
					FROM word_types
					WHERE LOWER(word_type) = LOWER(:wordType)
					  AND id <> :excludedId
				)
				""")
				.param("wordType", wordType)
				.param("excludedId", excludedId)
				.query(Boolean.class)
				.single();
	}

	/**
	 * Updates the name of an existing word type.
	 *
	 * @param id word type identifier
	 * @param wordType new name
	 */
	public void updateWordType(short id, String wordType) {
		jdbcClient.sql("""
				UPDATE word_types
				SET word_type = :wordType
				WHERE id = :id
				""")
				.param("wordType", wordType)
				.param("id", id)
				.update();
	}

	/**
	 * Checks whether any dictionary entry references the word type.
	 *
	 * @param id word type identifier
	 * @return {@code true} when at least one word uses the type
	 */
	public boolean isWordTypeInUse(short id) {
		return jdbcClient.sql("""
				SELECT EXISTS (SELECT 1 FROM dictionary WHERE word_type_id = :id)
				""")
				.param("id", id)
				.query(Boolean.class)
				.single();
	}

	/**
	 * Deletes a word type.
	 *
	 * @param id word type identifier
	 */
	public void deleteWordType(short id) {
		jdbcClient.sql("""
				DELETE FROM word_types
				WHERE id = :id
				""")
				.param("id", id)
				.update();
	}

}
