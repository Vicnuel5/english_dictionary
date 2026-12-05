import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DictionaryEntry } from '../models/dictionary-entry';
import { PageResponse } from '../models/page-response';
import { SearchRequestDTO } from '../models/search-request-dto';
import { WordRequestDTO } from '../models/word-request-dto';
import { WordType } from '../models/word-type';
import { WordTypeRequestDTO } from '../models/word-type-request-dto';

/**
 * Single place for every HTTP call to the backend.
 *
 * `providedIn: 'root'` makes Angular create one instance for the whole
 * application (a singleton), shared by every component that injects it.
 */
@Injectable({ providedIn: 'root' })
export class DictionaryApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api';

  createWord(request: WordRequestDTO): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/word-factory`, request);
  }

  getWord(id: number): Observable<DictionaryEntry> {
    return this.http.get<DictionaryEntry>(`${this.baseUrl}/word-factory/${id}`);
  }

  searchWords(request: SearchRequestDTO): Observable<PageResponse<DictionaryEntry>> {
    return this.http.post<PageResponse<DictionaryEntry>>(
      `${this.baseUrl}/word-search`,
      request,
    );
  }

  updateWord(id: number, request: WordRequestDTO): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/word-factory/${id}`, request);
  }

  deleteWord(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/word-factory/${id}`);
  }

  getAllWordTypes(): Observable<WordType[]> {
    return this.http.get<WordType[]>(`${this.baseUrl}/word-types`);
  }

  addWordType(request: WordTypeRequestDTO): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/word-types`, request);
  }

  updateWordType(id: number, request: WordTypeRequestDTO): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/word-types/${id}`, request);
  }

  deleteWordType(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/word-types/${id}`);
  }
}
