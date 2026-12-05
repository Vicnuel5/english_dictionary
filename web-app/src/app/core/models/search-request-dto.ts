/**
 * Filters and pagination sent when searching the user's words.
 *
 * The request body is required and must include `page` and `size`. `query` may
 * be omitted or blank to search all words.
 */
export interface SearchRequestDTO {
  query?: string;
  page: number;
  size: number;
}
