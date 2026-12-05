package com.example.backcore.repository;

import com.example.backcore.dto.WordResponseDTO;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * JDBC read queries over the dictionary rows owned by a user.
 *
 * <p>Every query binds {@code :userId} and filters by {@code user_id}, so reads
 * can only return the current user's rows. Methods are ordered from the
 * simplest query to the most complex one.
 */
@Repository
@RequiredArgsConstructor
public class WordSearchRepository {

	private final JdbcClient jdbcClient;

	/**
	 * Checks whether a word exists.
	 *
	 * @param userId owner of the word
	 * @param wordId word identifier
	 * @return {@code true} when the word exists for the user
	 */
	public boolean exists(long userId, long wordId) {
		return jdbcClient.sql("""
				SELECT EXISTS (
					SELECT 1
					FROM dictionary
					WHERE id = :wordId
					  AND user_id = :userId
				)
				""")
				.param("userId", userId)
				.param("wordId", wordId)
				.query(Boolean.class)
				.single();
	}

	/**
	 * Finds a word by id.
	 *
	 * @param userId owner of the word
	 * @param wordId word identifier
	 * @return the word, or empty when it does not exist for the user
	 */
	public Optional<WordResponseDTO> findById(long userId, long wordId) {
		return jdbcClient.sql("""
				SELECT d.id, d.word, d.translation, d.word_type_id, wt.word_type
				FROM dictionary d
				JOIN word_types wt ON wt.id = d.word_type_id
				WHERE d.id = :wordId
				  AND d.user_id = :userId
				""")
				.param("userId", userId)
				.param("wordId", wordId)
				.query((rs, rowNum) -> new WordResponseDTO(
						rs.getLong("id"),
						rs.getString("word"),
						rs.getString("translation"),
						rs.getShort("word_type_id"),
						rs.getString("word_type")))
				.optional();
	}

	/**
	 * Returns a page of all words.
	 *
	 * @param userId owner of the words
	 * @param limit maximum number of rows
	 * @param offset number of rows to skip
	 * @return the requested page ordered by word and id
	 */
	public List<WordResponseDTO> findAll(long userId, int limit, long offset) {
		return jdbcClient.sql("""
				SELECT d.id, d.word, d.translation, d.word_type_id, wt.word_type
				FROM dictionary d
				JOIN word_types wt ON wt.id = d.word_type_id
				WHERE d.user_id = :userId
				ORDER BY d.word, d.id
				LIMIT :limit OFFSET :offset
				""")
				.param("userId", userId)
				.param("limit", limit)
				.param("offset", offset)
				.query((rs, rowNum) -> new WordResponseDTO(
						rs.getLong("id"),
						rs.getString("word"),
						rs.getString("translation"),
						rs.getShort("word_type_id"),
						rs.getString("word_type")))
				.list();
	}

	/**
	 * Counts all words.
	 *
	 * @param userId owner of the words
	 * @return total number of words
	 */
	public long countAll(long userId) {
		return jdbcClient.sql("""
				SELECT COUNT(*)
				FROM dictionary
				WHERE user_id = :userId
				""")
				.param("userId", userId)
				.query(Long.class)
				.single();
	}

	/**
	 * Returns a page of words containing the query.
	 *
	 * <p>The match is case-insensitive and uses {@code ILIKE}. The query is
	 * wrapped in wildcards, so special SQL wildcard characters in the input are
	 * treated as part of the pattern.
	 *
	 * @param userId owner of the words
	 * @param query text to search for
	 * @param limit maximum number of rows
	 * @param offset number of rows to skip
	 * @return the requested page ordered by word and id
	 */
	public List<WordResponseDTO> findByContaining(
			long userId,
			String query,
			int limit,
			long offset) {
		String pattern = "%" + query + "%";

		return jdbcClient.sql("""
				SELECT d.id, d.word, d.translation, d.word_type_id, wt.word_type
				FROM dictionary d
				JOIN word_types wt ON wt.id = d.word_type_id
				WHERE d.user_id = :userId
				  AND d.word ILIKE :pattern
				ORDER BY d.word, d.id
				LIMIT :limit OFFSET :offset
				""")
				.param("userId", userId)
				.param("pattern", pattern)
				.param("limit", limit)
				.param("offset", offset)
				.query((rs, rowNum) -> new WordResponseDTO(
						rs.getLong("id"),
						rs.getString("word"),
						rs.getString("translation"),
						rs.getShort("word_type_id"),
						rs.getString("word_type")))
				.list();
	}

	/**
	 * Counts words containing the query.
	 *
	 * <p>The match is case-insensitive and uses {@code ILIKE}.
	 *
	 * @param userId owner of the words
	 * @param query text to search for
	 * @return total number of matching words
	 */
	public long countByContaining(long userId, String query) {
		String pattern = "%" + query + "%";

		return jdbcClient.sql("""
				SELECT COUNT(*)
				FROM dictionary
				WHERE user_id = :userId
				  AND word ILIKE :pattern
				""")
				.param("userId", userId)
				.param("pattern", pattern)
				.query(Long.class)
				.single();
	}
}
