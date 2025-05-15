import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NewsPageFormComponent } from './news-page-form.component';

describe('NewsPageFormComponent', () => {
  let component: NewsPageFormComponent;
  let fixture: ComponentFixture<NewsPageFormComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NewsPageFormComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NewsPageFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
