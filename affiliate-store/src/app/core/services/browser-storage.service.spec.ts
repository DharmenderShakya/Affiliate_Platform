import { PLATFORM_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { BrowserStorageService } from './browser-storage.service';

describe('BrowserStorageService', () => {
  afterEach(() => localStorage.clear());

  function createService(platform: 'browser' | 'server'): BrowserStorageService {
    TestBed.configureTestingModule({ providers: [{ provide: PLATFORM_ID, useValue: platform }] });
    return TestBed.inject(BrowserStorageService);
  }

  it('sets and gets a value in the browser', () => {
    const service = createService('browser');
    service.set('test-key', { a: 1 });
    expect(service.get<{ a: number } | null>('test-key', null)).toEqual({ a: 1 });
  });

  it('returns the fallback when the key is missing', () => {
    const service = createService('browser');
    expect(service.get('missing-key', 'fallback')).toBe('fallback');
  });

  it('removes a value', () => {
    const service = createService('browser');
    service.set('test-key', 'value');
    service.remove('test-key');
    expect(service.has('test-key')).toBeFalse();
  });

  it('has() reflects presence', () => {
    const service = createService('browser');
    expect(service.has('test-key')).toBeFalse();
    service.set('test-key', 'value');
    expect(service.has('test-key')).toBeTrue();
  });

  it('returns the fallback for invalid JSON instead of throwing', () => {
    const service = createService('browser');
    localStorage.setItem('bad-key', '{not-json');
    expect(service.get('bad-key', 'fallback')).toBe('fallback');
  });

  it('never reads localStorage on the server', () => {
    const service = createService('server');
    localStorage.setItem('test-key', JSON.stringify('should-not-be-read'));
    expect(service.get('test-key', 'fallback')).toBe('fallback');
    expect(service.has('test-key')).toBeFalse();
  });

  it('set() is a no-op on the server (does not throw, does not write)', () => {
    const service = createService('server');
    expect(() => service.set('server-key', 'value')).not.toThrow();
    expect(localStorage.getItem('server-key')).toBeNull();
  });

  it('remove()/clear() are no-ops on the server (do not throw)', () => {
    const service = createService('server');
    expect(() => service.remove('any-key')).not.toThrow();
    expect(() => service.clear()).not.toThrow();
  });
});
