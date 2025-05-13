import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DraftEventPageComponent } from './draft-event-page.component';

describe('DraftEventPageComponent', () => {
  let component: DraftEventPageComponent;
  let fixture: ComponentFixture<DraftEventPageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DraftEventPageComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DraftEventPageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
