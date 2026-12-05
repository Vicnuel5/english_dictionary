package com.example.backcore.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * JDBC writes for the dictionary rows owned by a user.
 *
 * <p>Every SQL statement binds {@code :userId} and filters by {@code user_id},
 * so writes can only affect the current user's rows.
 */
@Repository
@RequiredArgsConstructor
public class WordFactoryRepository {

	private final JdbcClient jdbcClient;

	/**
	 * Inserts a word.
	 *
	 * @param userId owner of the new word
	 * @param word word text
	 * @param translation translation text
	 * @param wordTypeId identifier of the word type
	 */
	public void save(long userId, String word, String translation, short wordTypeId) {
		jdbcClient.sql("""
				INSERT INTO dictionary (word, translation, word_type_id, user_id)
				VALUES (:word, :translation, :wordTypeId, :userId)
				""")
				.param("userId", userId)
				.param("word", word)
				.param("translation", translation)
				.param("wordTypeId", wordTypeId)
				.update();
	}

	/**
	 * Updates a word.
	 *
	 * @param userId owner of the word
	 * @param wordId word identifier
	 * @param word new word text
	 * @param translation new translation text
	 * @param wordTypeId new word type identifier
	 */
	public void update(long userId, long wordId, String word, String translation, short wordTypeId) {
		jdbcClient.sql("""
				UPDATE dictionary
				SET word = :word,
				    translation = :translation,
				    word_type_id = :wordTypeId
				WHERE id = :wordId
				  AND user_id = :userId
				""")
				.param("userId", userId)
				.param("word", word)
				.param("translation", translation)
				.param("wordTypeId", wordTypeId)
				.param("wordId", wordId)
				.update();
	}

	/**
	 * Deletes a word.
	 *
	 * @param userId owner of the word
	 * @param wordId word identifier
	 */
	public void delete(long userId, long wordId) {
		jdbcClient.sql("""
				DELETE FROM dictionary
				WHERE id = :wordId
				  AND user_id = :userId
				""")
				.param("userId", userId)
				.param("wordId", wordId)
				.update();
	}

}
