import { PLATFORM_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { createTestProduct } from '../../shared/testing/create-test-product';
import { CompareService, MAX_COMPARE_PRODUCTS } from './compare.service';

describe('CompareService', () => {
  let service: CompareService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [{ provide: PLATFORM_ID, useValue: 'browser' }] });
    service = TestBed.inject(CompareService);
  });

  afterEach(() => localStorage.clear());

  it('starts empty', () => {
    expect(service.getAll()).toEqual([]);
  });

  it('adds a product and reports "added"', () => {
    const result = service.add(createTestProduct('1'));
    expect(result).toBe('added');
    expect(service.isInCompare('1')).toBeTrue();
  });

  it('reports "already_added" instead of creating a duplicate', () => {
    const product = createTestProduct('1');
    service.add(product);
    const result = service.add(product);
    expect(result).toBe('already_added');
    expect(service.getAll().length).toBe(1);
  });

  it('allows adding up to MAX_COMPARE_PRODUCTS', () => {
    for (let i = 0; i < MAX_COMPARE_PRODUCTS; i++) {
      expect(service.add(createTestProduct(`${i}`))).toBe('added');
    }
    expect(service.getAll().length).toBe(MAX_COMPARE_PRODUCTS);
  });

  it('refuses to add beyond MAX_COMPARE_PRODUCTS instead of silently failing', () => {
    for (let i = 0; i < MAX_COMPARE_PRODUCTS; i++) {
      service.add(createTestProduct(`${i}`));
    }
    const result = service.add(createTestProduct('overflow'));
    expect(result).toBe('limit_reached');
    expect(service.getAll().length).toBe(MAX_COMPARE_PRODUCTS);
  });

  it('removes a product', () => {
    service.add(createTestProduct('1'));
    service.remove('1');
    expect(service.isInCompare('1')).toBeFalse();
  });

  it('toggle() adds then removes', () => {
    const product = createTestProduct('1');
    expect(service.toggle(product)).toBe('added');
    expect(service.toggle(product)).toBe('removed');
    expect(service.isInCompare('1')).toBeFalse();
  });

  it('clear() empties the compare list', () => {
    service.add(createTestProduct('1'));
    service.add(createTestProduct('2'));
    service.clear();
    expect(service.getAll()).toEqual([]);
  });

  it('persists items under the affiliate_compare storage key', () => {
    service.add(createTestProduct('1'));
    const raw = localStorage.getItem('affiliate_compare');
    expect(raw).not.toBeNull();
    expect(JSON.parse(raw as string).length).toBe(1);
  });

  it('count$ reflects the current item count reactively', () => {
    const counts: number[] = [];
    service.count$.subscribe((count) => counts.push(count));
    service.add(createTestProduct('1'));
    service.add(createTestProduct('2'));
    expect(counts).toEqual([0, 1, 2]);
  });
});
