package com.example.backcore.repository;

import com.example.backcore.dto.WordTypeResponseDTO;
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
	 * Inserts a word type.
	 *
	 * @param wordType name of the word type
	 */
	public void save(String wordType) {
		jdbcClient.sql("""
				INSERT INTO word_types (word_type)
				VALUES (:wordType)
				""")
				.param("wordType", wordType)
				.update();
	}

	/**
	 * Updates the name of an existing word type.
	 *
	 * @param id word type identifier
	 * @param wordType new name
	 */
	public void update(short id, String wordType) {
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
	 * Deletes a word type.
	 *
	 * @param id word type identifier
	 */
	public void delete(short id) {
		jdbcClient.sql("""
				DELETE FROM word_types
				WHERE id = :id
				""")
				.param("id", id)
				.update();
	}


	/**
	 * Returns all word types ordered by name.
	 *
	 * @return every word type
	 */
	public List<WordTypeResponseDTO> findAll() {
		return jdbcClient.sql("""
				SELECT id, word_type
				FROM word_types
				ORDER BY word_type
				""")
				.query((rs, rowNum) -> new WordTypeResponseDTO(
						rs.getShort("id"),
						rs.getString("word_type")))
				.list();
	}

	/**
	 * Checks whether a word type exists.
	 *
	 * @param id word type identifier
	 * @return {@code true} when the word type exists
	 */
	public boolean exists(short id) {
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
	 * @param excludedId id of the type being renamed
	 * @param wordType name to check
	 * @return {@code true} when another type uses the name
	 */
	public boolean exists(short excludedId, String wordType) {
		return jdbcClient.sql("""
				SELECT EXISTS (
					SELECT 1
					FROM word_types
					WHERE LOWER(word_type) = LOWER(:wordType)
					  AND id <> :excludedId
				)
				""")
				.param("excludedId", excludedId)
				.param("wordType", wordType)
				.query(Boolean.class)
				.single();
	}



	/**
	 * Checks whether any dictionary entry references the word type.
	 *
	 * @param id word type identifier
	 * @return {@code true} when at least one word uses the type
	 */
	public boolean existsInDictionary(short id) {
		return jdbcClient.sql("""
				SELECT EXISTS (SELECT 1 FROM dictionary WHERE word_type_id = :id)
				""")
				.param("id", id)
				.query(Boolean.class)
				.single();
	}


}
