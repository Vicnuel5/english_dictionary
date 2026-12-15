import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Pagination } from '../../core/components/pagination/pagination';
import { DictionaryEntry } from '../../core/models/dictionary-entry';
import { DictionaryApi } from '../../core/services/dictionary-api';
import { NotificationService } from '../../core/services/notification';

@Component({
  selector: 'app-search',
  imports: [Pagination],
  styleUrl: './search.css',
  templateUrl: './search.html',
})
export class Search implements OnInit {
  private readonly api = inject(DictionaryApi);
  private readonly notificationService = inject(NotificationService);
  private readonly router = inject(Router);

  protected readonly query = signal('');
  protected readonly submittedQuery = signal('');
  protected readonly results = signal<DictionaryEntry[]>([]);
  protected readonly searched = signal(false);
  protected readonly loading = signal(false);
  protected readonly error = signal(false);
  protected readonly page = signal(0);
  protected readonly pageSize = signal(20);
  protected readonly totalElements = signal(0);

  protected readonly deletingId = signal<number | null>(null);

  ngOnInit(): void {
    // An empty query means "no filter" (wildcard), so the first page loads on page open.
    this.executeSearch('', 0);
  }

  protected onQueryInput(event: Event): void {
    this.query.set((event.target as HTMLInputElement).value);
    this.error.set(false);
  }

  protected search(event: Event): void {
    event.preventDefault();

    if (this.loading()) {
      return;
    }

    this.executeSearch(this.query().trim(), 0);
  }

  protected onPageChange(page: number): void {
    if (this.loading()) {
      return;
    }

    this.executeSearch(this.submittedQuery(), page);
  }

  protected onPageSizeChange(size: number): void {
    if (this.loading() || size === this.pageSize()) {
      return;
    }

    this.pageSize.set(size);
    this.executeSearch(this.submittedQuery(), 0);
  }

  protected copyWord(entry: DictionaryEntry): void {
    if (this.deletingId() !== null) {
      return;
    }

    this.router.navigate(['/word-factory/copy'], { state: { wordId: entry.id } });
  }

  protected editWord(entry: DictionaryEntry): void {
    if (this.deletingId() !== null) {
      return;
    }

    this.router.navigate(['/word-factory/edit'], { state: { wordId: entry.id } });
  }

  protected deleteWord(entry: DictionaryEntry): void {
    if (this.deletingId() !== null) {
      return;
    }

    const confirmed = window.confirm(`Delete the word "${entry.word}"?`);

    if (!confirmed) {
      return;
    }

    this.deletingId.set(entry.id);

    this.api.deleteWord(entry.id).subscribe({
      next: () => {
        this.deletingId.set(null);
        this.notificationService.success('Word deleted.');
        this.reloadCurrentPage();
      },
      error: (error: unknown) => {
        this.deletingId.set(null);

        if (error instanceof HttpErrorResponse && error.status === 404) {
          this.notificationService.error('Word not found.');
        } else {
          this.notificationService.error('Could not delete the word.');
        }

        console.error('[dictionary] delete word request failed:', error);
      },
    });
  }

  private reloadCurrentPage(): void {
    this.executeSearch(this.submittedQuery(), this.page());
  }

  private executeSearch(query: string, page: number): void {
    this.submittedQuery.set(query);
    this.loading.set(true);
    this.error.set(false);

    this.api.searchWords({ query, page, size: this.pageSize() }).subscribe({
      next: (response) => {
        if (response.content.length === 0 && response.page > 0 && response.totalElements > 0) {
          this.executeSearch(query, response.page - 1);
          return;
        }

        this.results.set(response.content);
        this.page.set(response.page);
        this.pageSize.set(response.size);
        this.totalElements.set(response.totalElements);
        this.searched.set(true);
        this.loading.set(false);
      },
      error: (requestError: unknown) => {
        this.results.set([]);
        this.totalElements.set(0);
        this.searched.set(false);
        this.loading.set(false);
        this.error.set(true);
        this.notificationService.error('Could not search words.');
        console.error('[dictionary] search request failed:', requestError);
      },
    });
  }
}
