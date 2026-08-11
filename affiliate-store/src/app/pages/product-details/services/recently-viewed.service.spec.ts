import { PLATFORM_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { createTestProduct } from '../../../shared/testing/create-test-product';
import { RECENTLY_VIEWED_LIMIT, RecentlyViewedService } from './recently-viewed.service';

describe('RecentlyViewedService', () => {
  let service: RecentlyViewedService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [{ provide: PLATFORM_ID, useValue: 'browser' }] });
    service = TestBed.inject(RecentlyViewedService);
  });

  afterEach(() => localStorage.clear());

  it('starts empty', () => {
    expect(service.getAll()).toEqual([]);
  });

  it('records a product view', () => {
    service.record(createTestProduct('a'));
    expect(service.getAll().map((p) => p.slug)).toEqual(['product-a']);
  });

  it('puts the newest viewed product first', () => {
    service.record(createTestProduct('a'));
    service.record(createTestProduct('b'));
    expect(service.getAll().map((p) => p.slug)).toEqual(['product-b', 'product-a']);
  });

  it('moves a re-viewed product to the front instead of duplicating it', () => {
    service.record(createTestProduct('a'));
    service.record(createTestProduct('b'));
    service.record(createTestProduct('a'));
    expect(service.getAll().map((p) => p.slug)).toEqual(['product-a', 'product-b']);
  });

  it('caps stored entries at RECENTLY_VIEWED_LIMIT', () => {
    for (let i = 0; i < RECENTLY_VIEWED_LIMIT + 5; i++) {
      service.record(createTestProduct(`p${i}`));
    }
    expect(service.getAll().length).toBe(RECENTLY_VIEWED_LIMIT);
    // Most recently viewed (last recorded) should have survived the cap.
    expect(service.getAll()[0].slug).toBe(`product-p${RECENTLY_VIEWED_LIMIT + 4}`);
  });

  it('excludes the given slug when asked (Product Details page excludes itself)', () => {
    service.record(createTestProduct('a'));
    service.record(createTestProduct('b'));
    expect(service.getAll('product-a').map((p) => p.slug)).toEqual(['product-b']);
  });

  it('removes a product by slug', () => {
    service.record(createTestProduct('a'));
    service.remove('product-a');
    expect(service.getAll()).toEqual([]);
  });

  it('clear() empties the list', () => {
    service.record(createTestProduct('a'));
    service.record(createTestProduct('b'));
    service.clear();
    expect(service.getAll()).toEqual([]);
  });

  it('count$ reflects the current entry count reactively', () => {
    const counts: number[] = [];
    service.count$.subscribe((count) => counts.push(count));
    service.record(createTestProduct('a'));
    service.record(createTestProduct('b'));
    expect(counts).toEqual([0, 1, 2]);
  });
});
