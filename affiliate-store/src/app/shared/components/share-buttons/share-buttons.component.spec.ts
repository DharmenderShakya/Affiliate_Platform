import { PLATFORM_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ShareButtonsComponent } from './share-buttons.component';

describe('ShareButtonsComponent', () => {
  const url = 'https://www.affiliatestore.com/product/nike-air-max-90';
  const title = 'Nike Air Max 90';

  function createComponent(platform: 'browser' | 'server'): ShareButtonsComponent {
    TestBed.configureTestingModule({
      declarations: [ShareButtonsComponent],
      providers: [{ provide: PLATFORM_ID, useValue: platform }],
    });
    const fixture = TestBed.createComponent(ShareButtonsComponent);
    fixture.componentInstance.url = url;
    fixture.componentInstance.title = title;
    return fixture.componentInstance;
  }

  it('builds a public-URL-based Facebook share link', () => {
    const component = createComponent('browser');
    expect(component.facebookUrl).toContain('facebook.com/sharer');
    expect(component.facebookUrl).toContain(encodeURIComponent(url));
  });

  it('builds a Twitter/X share link including the title and URL', () => {
    const component = createComponent('browser');
    expect(component.twitterUrl).toContain('twitter.com/intent/tweet');
    expect(component.twitterUrl).toContain(encodeURIComponent(title));
    expect(component.twitterUrl).toContain(encodeURIComponent(url));
  });

  it('builds a LinkedIn share link', () => {
    const component = createComponent('browser');
    expect(component.linkedInUrl).toContain('linkedin.com/sharing');
    expect(component.linkedInUrl).toContain(encodeURIComponent(url));
  });

  it('builds a WhatsApp share link', () => {
    const component = createComponent('browser');
    expect(component.whatsAppUrl).toContain('wa.me');
    expect(component.whatsAppUrl).toContain(encodeURIComponent(url));
  });

  // navigator.share is normally an inherited prototype method, so `delete navigator.share`
  // alone can't remove it (nothing "own" to delete) and a plain property spy doesn't apply
  // to non-accessor methods. Shadowing with an own property via defineProperty is the
  // reliable way to force it present/absent for a test, regardless of what the browser
  // running the suite natively supports.
  function stubNativeShare(value: typeof navigator.share | undefined): void {
    Object.defineProperty(navigator, 'share', { value, configurable: true });
  }

  afterEach(() => {
    delete (navigator as { share?: unknown }).share;
  });

  it('reports native share unavailable when navigator.share does not exist', () => {
    stubNativeShare(undefined);
    const component = createComponent('browser');
    expect(component.canUseNativeShare).toBeFalse();
  });

  it('reports native share available when navigator.share exists in the browser', () => {
    stubNativeShare(() => Promise.resolve());
    const component = createComponent('browser');
    expect(component.canUseNativeShare).toBeTrue();
  });

  it('never reports native share available during SSR, even if navigator.share exists', () => {
    stubNativeShare(() => Promise.resolve());
    const component = createComponent('server');
    expect(component.canUseNativeShare).toBeFalse();
  });

  it('copyLink() does not throw when the clipboard API is unavailable during SSR', async () => {
    const component = createComponent('server');
    await expectAsync(component.copyLink()).toBeResolved();
    expect(component.copied).toBeFalse();
  });
});
