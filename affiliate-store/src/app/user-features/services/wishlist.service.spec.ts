import { PLATFORM_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { createTestProduct } from '../../shared/testing/create-test-product';
import { WishlistService } from './wishlist.service';

describe('WishlistService', () => {
  let service: WishlistService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [{ provide: PLATFORM_ID, useValue: 'browser' }] });
    service = TestBed.inject(WishlistService);
  });

  afterEach(() => localStorage.clear());

  it('starts empty', () => {
    expect(service.getAll()).toEqual([]);
  });

  it('adds a product', () => {
    service.add(createTestProduct('1'));
    expect(service.isInWishlist('1')).toBeTrue();
    expect(service.getAll().length).toBe(1);
  });

  it('does not add the same product twice', () => {
    const product = createTestProduct('1');
    service.add(product);
    service.add(product);
    expect(service.getAll().length).toBe(1);
  });

  it('removes a product', () => {
    service.add(createTestProduct('1'));
    service.remove('1');
    expect(service.isInWishlist('1')).toBeFalse();
    expect(service.getAll()).toEqual([]);
  });

  it('toggle() adds then removes', () => {
    const product = createTestProduct('1');
    service.toggle(product);
    expect(service.isInWishlist('1')).toBeTrue();
    service.toggle(product);
    expect(service.isInWishlist('1')).toBeFalse();
  });

  it('clear() empties the wishlist', () => {
    service.add(createTestProduct('1'));
    service.add(createTestProduct('2'));
    service.clear();
    expect(service.getAll()).toEqual([]);
  });

  it('persists items under the affiliate_wishlist storage key', () => {
    service.add(createTestProduct('1'));
    const raw = localStorage.getItem('affiliate_wishlist');
    expect(raw).not.toBeNull();
    expect(JSON.parse(raw as string).length).toBe(1);
  });

  it('restores previously persisted items on construction', () => {
    service.add(createTestProduct('1'));

    // Force a fresh injector so WishlistService (and BrowserStorageService) are reconstructed from scratch.
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({ providers: [{ provide: PLATFORM_ID, useValue: 'browser' }] });
    const restored = TestBed.inject(WishlistService);

    expect(restored.isInWishlist('1')).toBeTrue();
  });

  it('count$ reflects the current item count reactively', () => {
    const counts: number[] = [];
    service.count$.subscribe((count) => counts.push(count));
    service.add(createTestProduct('1'));
    service.add(createTestProduct('2'));
    service.remove('1');
    expect(counts).toEqual([0, 1, 2, 1]);
  });

  it('ids$ reflects the current set of wishlisted product ids', () => {
    let latest: Set<string> = new Set();
    service.ids$.subscribe((ids) => (latest = ids));
    service.add(createTestProduct('1'));
    expect(latest.has('1')).toBeTrue();
    expect(latest.has('2')).toBeFalse();
  });
});
