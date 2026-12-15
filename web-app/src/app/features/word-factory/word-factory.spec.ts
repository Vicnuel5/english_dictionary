import { Location } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Data, provideRouter, Router } from '@angular/router';
import { vi } from 'vitest';
import { NotificationService } from '../../core/services/notification';
import { WordFactory } from './word-factory';

const wordTypeOptions = [
  { id: 1, wordType: 'noun' },
  { id: 2, wordType: 'verb' },
];

const savedWord = {
  id: 3,
  word: 'apple',
  translation: 'manzana',
  wordTypeId: 2,
  wordType: 'verb',
};

describe('WordFactory', () => {
  let http: HttpTestingController;
  let notifications: NotificationService;
  let route: { snapshot: { data: Data } };
  let locationState: unknown;

  beforeEach(async () => {
    route = { snapshot: { data: {} } };
    locationState = null;

    await TestBed.configureTestingModule({
      imports: [WordFactory],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: route },
        { provide: Location, useValue: { getState: () => locationState } },
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    notifications = TestBed.inject(NotificationService);
  });

  afterEach(() => {
    vi.restoreAllMocks();
    notifications.notifications().forEach((notification) => notifications.dismiss(notification.id));
    http.verify();
  });

  it('should create the component and load the word types', async () => {
    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    const request = http.expectOne('/api/word-types');

    expect(request.request.method).toBe('GET');

    request.flush(wordTypeOptions);

    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render the Word factory form in create mode', async () => {
    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('.title')?.textContent).toContain('Add word');
    expect(compiled.querySelector('.subtitle')?.textContent).toContain(
      'Enter the word, its translation and word type.',
    );
    expect(compiled.querySelectorAll('input').length).toBe(2);
    expect(compiled.querySelector('#wordType')).toBeTruthy();
    expect(compiled.querySelector('button[type="submit"]')?.textContent).toContain('Save');
    expect(compiled.querySelector('.secondary')).toBeNull();
  });

  it('should load the word types into the select', async () => {
    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;
    const select = compiled.querySelector<HTMLSelectElement>('#wordType')!;

    expect(select.disabled).toBe(false);
    expect(select.options.length).toBe(3);
    expect(select.options[0].hidden).toBe(true);
    expect(select.options[1].textContent).toContain('noun');
    expect(select.options[2].textContent).toContain('verb');
  });

  it('should create a word and clear the form when submitted', async () => {
    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;
    const word = compiled.querySelector<HTMLInputElement>('#word')!;
    const translation = compiled.querySelector<HTMLInputElement>('#translation')!;
    const wordType = compiled.querySelector<HTMLSelectElement>('#wordType')!;

    word.value = 'apple';
    word.dispatchEvent(new Event('input'));
    translation.value = 'manzana';
    translation.dispatchEvent(new Event('input'));
    wordType.value = '2';
    wordType.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    compiled.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));

    const request = http.expectOne('/api/word-factory');

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      word: 'apple',
      translation: 'manzana',
      wordTypeId: 2,
    });

    request.flush(null, { status: 204, statusText: 'No Content' });
    fixture.detectChanges();
    await fixture.whenStable();

    expect(notifications.notifications()).toContainEqual(
      expect.objectContaining({ type: 'success', message: 'Word added.' }),
    );
    expect(word.value).toBe('');
    expect(translation.value).toBe('');
    expect(wordType.value).toBe('');
  });

  it('should show an error notification when the word cannot be added', async () => {
    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;
    const word = compiled.querySelector<HTMLInputElement>('#word')!;
    const translation = compiled.querySelector<HTMLInputElement>('#translation')!;
    const wordType = compiled.querySelector<HTMLSelectElement>('#wordType')!;

    word.value = 'apple';
    word.dispatchEvent(new Event('input'));
    translation.value = 'manzana';
    translation.dispatchEvent(new Event('input'));
    wordType.value = '1';
    wordType.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    compiled.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));

    http
      .expectOne('/api/word-factory')
      .flush('Server error', { status: 500, statusText: 'Internal Server Error' });

    fixture.detectChanges();
    await fixture.whenStable();

    expect(notifications.notifications()).toContainEqual(
      expect.objectContaining({ type: 'error', message: 'Could not add the word.' }),
    );
  });

  it('should prefill the form when editing a saved word', async () => {
    route.snapshot.data = { edit: true };
    locationState = { wordId: 3 };

    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);
    http.expectOne('/api/word-factory/3').flush(savedWord);

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('.title')?.textContent).toContain('Edit word');
    expect(compiled.querySelector('.subtitle')?.textContent).toContain(
      'Enter the word, its translation and word type.',
    );
    expect(compiled.querySelector<HTMLInputElement>('#word')!.value).toBe('apple');
    expect(compiled.querySelector<HTMLInputElement>('#translation')!.value).toBe('manzana');
    expect(compiled.querySelector<HTMLSelectElement>('#wordType')!.value).toBe('2');
    expect(compiled.querySelector('button[type="submit"]')?.textContent).toContain('Save');
    expect(compiled.querySelector('.secondary')?.textContent).toContain('Cancel');
  });

  it('should prefill the form in copy mode and create a new word when submitted', async () => {
    route.snapshot.data = { copy: true };
    locationState = { wordId: 3 };

    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);
    http.expectOne('/api/word-factory/3').flush(savedWord);

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('.title')?.textContent).toContain('Copy word');
    expect(compiled.querySelector('.subtitle')?.textContent).toContain(
      'Review the copied data and save it as a new word.',
    );
    expect(compiled.querySelector<HTMLInputElement>('#word')!.value).toBe('apple');
    expect(compiled.querySelector<HTMLInputElement>('#translation')!.value).toBe('manzana');
    expect(compiled.querySelector<HTMLSelectElement>('#wordType')!.value).toBe('2');
    expect(compiled.querySelector('.secondary')?.textContent).toContain('Cancel');

    compiled.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));

    const request = http.expectOne('/api/word-factory');

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      word: 'apple',
      translation: 'manzana',
      wordTypeId: 2,
    });

    request.flush(null, { status: 204, statusText: 'No Content' });
    fixture.detectChanges();
    await fixture.whenStable();

    expect(notifications.notifications()).toContainEqual(
      expect.objectContaining({ type: 'success', message: 'Word added.' }),
    );
    expect(navigate).toHaveBeenCalledWith(['/word-search']);
  });

  it('should update the edited word and navigate back to search', async () => {
    route.snapshot.data = { edit: true };
    locationState = { wordId: 3 };

    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);
    http.expectOne('/api/word-factory/3').flush(savedWord);

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;
    const word = compiled.querySelector<HTMLInputElement>('#word')!;
    const translation = compiled.querySelector<HTMLInputElement>('#translation')!;
    const wordType = compiled.querySelector<HTMLSelectElement>('#wordType')!;

    word.value = 'apricot';
    word.dispatchEvent(new Event('input'));
    translation.value = 'albaricoque';
    translation.dispatchEvent(new Event('input'));
    wordType.value = '1';
    wordType.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    compiled.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));

    const request = http.expectOne('/api/word-factory/3');

    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({
      word: 'apricot',
      translation: 'albaricoque',
      wordTypeId: 1,
    });

    request.flush(null, { status: 204, statusText: 'No Content' });
    fixture.detectChanges();
    await fixture.whenStable();

    expect(notifications.notifications()).toContainEqual(
      expect.objectContaining({ type: 'success', message: 'Word updated.' }),
    );
    expect(navigate).toHaveBeenCalledWith(['/word-search']);
  });

  it('should show an error when the word to edit cannot be loaded', async () => {
    route.snapshot.data = { edit: true };
    locationState = { wordId: 99 };

    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);
    http
      .expectOne('/api/word-factory/99')
      .flush('Not found', { status: 404, statusText: 'Not Found' });

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('.subtitle')?.textContent).toContain(
      'The word could not be loaded.',
    );
    expect(compiled.querySelector('form')).toBeNull();
    expect(notifications.notifications()).toContainEqual(
      expect.objectContaining({ type: 'error', message: 'Word not found.' }),
    );

    compiled.querySelector<HTMLButtonElement>('.secondary')!.click();

    expect(navigate).toHaveBeenCalledWith(['/word-search']);
  });

  it('should show an error when edit mode has no word id in navigation state', async () => {
    route.snapshot.data = { edit: true };
    locationState = {};

    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    const fixture = TestBed.createComponent(WordFactory);
    await fixture.whenStable();

    http.expectOne('/api/word-types').flush(wordTypeOptions);

    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('.subtitle')?.textContent).toContain(
      'The word could not be loaded.',
    );
    expect(compiled.querySelector('form')).toBeNull();
    expect(notifications.notifications()).toContainEqual(
      expect.objectContaining({ type: 'error', message: 'Word not found.' }),
    );
    http.expectNone((req) => req.url.startsWith('/api/word-factory/'));

    compiled.querySelector<HTMLButtonElement>('.secondary')!.click();

    expect(navigate).toHaveBeenCalledWith(['/word-search']);
  });
});
