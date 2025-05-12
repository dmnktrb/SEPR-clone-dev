import { ComponentFixture, TestBed } from "@angular/core/testing";

import { EventPopularOverviewComponent } from "./eventPopularOverview.component";

describe("EventOverviewComponent", () => {
  let component: EventPopularOverviewComponent;
  let fixture: ComponentFixture<EventPopularOverviewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EventPopularOverviewComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(EventPopularOverviewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it("should create", () => {
    expect(component).toBeTruthy();
  });
});
