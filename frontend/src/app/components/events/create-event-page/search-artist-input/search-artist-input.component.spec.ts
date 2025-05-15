import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SearchArtistInputComponent } from './search-artist-input.component';

describe('SearchArtistInputComponent', () => {
  let component: SearchArtistInputComponent;
  let fixture: ComponentFixture<SearchArtistInputComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SearchArtistInputComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SearchArtistInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
