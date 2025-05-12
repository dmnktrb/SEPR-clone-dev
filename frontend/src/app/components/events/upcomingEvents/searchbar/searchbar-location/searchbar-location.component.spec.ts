import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SearchbarLocationComponent } from './searchbar-location.component';

describe('SearchbarLocationComponent', () => {
  let component: SearchbarLocationComponent;
  let fixture: ComponentFixture<SearchbarLocationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SearchbarLocationComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SearchbarLocationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
