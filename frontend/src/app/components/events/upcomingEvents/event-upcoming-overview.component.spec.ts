import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EventUpcomingOverviewComponent } from './event-upcoming-overview.component';

describe('EventUpcomingOverviewComponent', () => {
  let component: EventUpcomingOverviewComponent;
  let fixture: ComponentFixture<EventUpcomingOverviewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EventUpcomingOverviewComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EventUpcomingOverviewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
