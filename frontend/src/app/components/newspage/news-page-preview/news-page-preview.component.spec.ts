import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NewsPagePreviewComponent } from './news-page-preview.component';

describe('NewsPagePreviewComponent', () => {
  let component: NewsPagePreviewComponent;
  let fixture: ComponentFixture<NewsPagePreviewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NewsPagePreviewComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NewsPagePreviewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
