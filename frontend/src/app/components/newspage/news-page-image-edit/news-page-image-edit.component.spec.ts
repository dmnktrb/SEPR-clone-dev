import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NewsPageImageEditComponent } from './news-page-image-edit.component';

describe('NewsPageImageEditComponent', () => {
  let component: NewsPageImageEditComponent;
  let fixture: ComponentFixture<NewsPageImageEditComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NewsPageImageEditComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NewsPageImageEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
