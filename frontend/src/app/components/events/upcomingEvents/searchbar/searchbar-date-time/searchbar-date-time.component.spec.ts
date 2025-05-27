import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SearchbarDateTimeComponent } from './searchbar-date-time.component';

describe('SearchbarDateTimeComponent', () => {
  let component: SearchbarDateTimeComponent;
  let fixture: ComponentFixture<SearchbarDateTimeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SearchbarDateTimeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SearchbarDateTimeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
