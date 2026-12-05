import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
    }).compileComponents();
  });

  it('should render only the router outlet, leaving pages to the routes', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const root = fixture.nativeElement as HTMLElement;

    const tagNames = Array.from(root.children, (child) => child.tagName.toLowerCase());

    expect(tagNames).toEqual(['router-outlet']);
  });
});
