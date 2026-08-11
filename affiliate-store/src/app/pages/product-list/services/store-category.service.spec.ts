import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { StoreCategoryService } from './store-category.service';

describe('StoreCategoryService', () => {
  let service: StoreCategoryService;
  let httpMock: HttpTestingController;
  const url = `${environment.apiBaseUrl}/store/categories`;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [HttpClientTestingModule] });
    service = TestBed.inject(StoreCategoryService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('shares one HTTP request across multiple callers instead of issuing a duplicate request per page', () => {
    let firstResult: unknown;
    let secondResult: unknown;
    service.list().subscribe((result) => (firstResult = result));
    service.list().subscribe((result) => (secondResult = result));

    const req = httpMock.expectOne(url);
    req.flush([{ id: '1', name: 'Shoes', slug: 'shoes', imageUrl: null, parentId: null, productCount: 3 }]);

    expect(firstResult).toEqual(secondResult);
  });

  it('caches the response so a later call does not trigger a second HTTP request', () => {
    service.list().subscribe();
    httpMock.expectOne(url).flush([]);

    service.list().subscribe();
    const pending = httpMock.match(url);
    expect(pending.length).toBe(0);
  });

  it('does not permanently cache a failed request — the next call retries', () => {
    service.list().subscribe({ error: () => undefined });
    httpMock.expectOne(url).error(new ProgressEvent('network error'));

    let result: unknown;
    service.list().subscribe((res) => (result = res));
    httpMock.expectOne(url).flush([{ id: '1', name: 'Shoes', slug: 'shoes', imageUrl: null, parentId: null, productCount: 3 }]);

    expect((result as unknown[]).length).toBe(1);
  });
});
