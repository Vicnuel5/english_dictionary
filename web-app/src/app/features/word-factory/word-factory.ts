import { Location } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { WordRequestDTO } from '../../core/models/word-request-dto';
import { WordType } from '../../core/models/word-type';
import { DictionaryApi } from '../../core/services/dictionary-api';
import { NotificationService } from '../../core/services/notification';

@Component({
  selector: 'app-word-factory',
  styleUrl: './word-factory.css',
  templateUrl: './word-factory.html',
})
export class WordFactory implements OnInit {
  private readonly api = inject(DictionaryApi);
  private readonly notificationService = inject(NotificationService);
  private readonly route = inject(ActivatedRoute);
  private readonly location = inject(Location);
  private readonly router = inject(Router);

  protected readonly word = signal('');
  protected readonly translation = signal('');
  protected readonly wordTypeId = signal<number | null>(null);
  protected readonly wordTypes = signal<WordType[]>([]);
  protected readonly typesLoading = signal(true);
  protected readonly wordId = signal<number | null>(null);
  protected readonly isEditing = computed(() => this.wordId() !== null);
  protected readonly isCopying = signal(false);
  protected readonly formTitle = computed(() => {
    if (this.isCopying()) {
      return 'Copy word';
    }

    return this.isEditing() ? 'Edit word' : 'Add word';
  });
  protected readonly formSubtitle = computed(() =>
    this.isCopying()
      ? 'Review the copied data and save it as a new word.'
      : 'Enter the word, its translation and word type.',
  );
  protected readonly wordLoading = signal(false);
  protected readonly loadError = signal(false);
  protected readonly saving = signal(false);

  ngOnInit(): void {
    this.loadWordTypes();

    const copy = this.route.snapshot.data['copy'] === true;
    const edit = this.route.snapshot.data['edit'] === true;
    this.isCopying.set(copy);

    if (copy || edit) {
      const id = this.wordIdFromNavigationState();

      if (id !== null) {
        this.loadWord(id, copy);
      } else {
        this.loadError.set(true);
        this.notificationService.error('Word not found.');
      }
    }
  }

  protected onWordInput(event: Event): void {
    this.word.set((event.target as HTMLInputElement).value);
  }

  protected onTranslationInput(event: Event): void {
    this.translation.set((event.target as HTMLInputElement).value);
  }

  protected onWordTypeChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.wordTypeId.set(value ? Number(value) : null);
  }

  protected saveWord(event: Event): void {
    event.preventDefault();

    if (this.saving()) {
      return;
    }

    const word = this.word().trim();
    const translation = this.translation().trim();
    const wordTypeId = this.wordTypeId();

    if (!word || !translation || wordTypeId === null) {
      this.notificationService.error('Word, translation and word type are required.');
      return;
    }

    const request: WordRequestDTO = { word, translation, wordTypeId };
    const id = this.wordId();

    this.saving.set(true);

    const saveRequest = id === null
      ? this.api.createWord(request)
      : this.api.updateWord(id, request);

    saveRequest.subscribe({
      next: () => {
        this.saving.set(false);

        if (id === null) {
          this.notificationService.success('Word added.');

          if (this.isCopying()) {
            this.router.navigate(['/word-search']);
          } else {
            this.resetForm();
          }
        } else {
          this.notificationService.success('Word updated.');
          this.router.navigate(['/word-search']);
        }
      },
      error: (error: unknown) => {
        this.saving.set(false);
        this.showSaveError(error, id !== null);
        console.error('[dictionary] save word request failed:', error);
      },
    });
  }

  protected goToSearch(): void {
    this.router.navigate(['/word-search']);
  }

  private wordIdFromNavigationState(): number | null {
    const state = this.location.getState();

    if (state === null || typeof state !== 'object' || !('wordId' in state)) {
      return null;
    }

    const wordId = (state as { wordId?: unknown }).wordId;

    return typeof wordId === 'number' && Number.isInteger(wordId) && wordId > 0
      ? wordId
      : null;
  }

  private loadWord(id: number, copy: boolean): void {
    if (!copy) {
      this.wordId.set(id);
    }

    this.wordLoading.set(true);
    this.loadError.set(false);

    this.api.getWord(id).subscribe({
      next: (entry) => {
        this.word.set(entry.word);
        this.translation.set(entry.translation);
        this.wordTypeId.set(entry.wordTypeId);
        this.wordLoading.set(false);
      },
      error: (error: unknown) => {
        this.wordLoading.set(false);
        this.loadError.set(true);
        this.notificationService.error(
          error instanceof HttpErrorResponse && error.status === 404
            ? 'Word not found.'
            : 'Could not load the word.',
        );
        console.error('[dictionary] load word request failed:', error);
      },
    });
  }

  private loadWordTypes(): void {
    this.typesLoading.set(true);

    this.api.getAllWordTypes().subscribe({
      next: (wordTypes) => {
        this.wordTypes.set(wordTypes);
        this.typesLoading.set(false);

        if (!wordTypes.length) {
          this.notificationService.error(
            'No word types available. Add one in the Word types tab.',
          );
        }
      },
      error: (error: unknown) => {
        this.wordTypes.set([]);
        this.typesLoading.set(false);
        this.notificationService.error('Could not load word types.');
        console.error('[dictionary] load word types request failed:', error);
      },
    });
  }

  private showSaveError(error: unknown, editing: boolean): void {
    if (editing) {
      if (error instanceof HttpErrorResponse && error.status === 404) {
        this.notificationService.error('Word not found.');
      } else if (error instanceof HttpErrorResponse && error.status === 400) {
        this.notificationService.error('The selected word type is not valid.');
      } else {
        this.notificationService.error('Could not update the word.');
      }

      return;
    }

    this.notificationService.error(
      error instanceof HttpErrorResponse && error.status === 400
        ? 'The selected word type is not valid.'
        : 'Could not add the word.',
    );
  }

  private resetForm(): void {
    this.word.set('');
    this.translation.set('');
    this.wordTypeId.set(null);
  }
}
