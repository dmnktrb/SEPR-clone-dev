import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SearchbarEventsComponent } from './searchbar-events.component';

describe('SearchbarEventsComponent', () => {
  let component: SearchbarEventsComponent;
  let fixture: ComponentFixture<SearchbarEventsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SearchbarEventsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SearchbarEventsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
