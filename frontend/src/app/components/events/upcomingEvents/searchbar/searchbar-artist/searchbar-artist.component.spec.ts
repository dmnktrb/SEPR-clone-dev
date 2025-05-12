import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SearchbarArtistComponent } from './searchbar-artist.component';

describe('SearchbarArtistComponent', () => {
  let component: SearchbarArtistComponent;
  let fixture: ComponentFixture<SearchbarArtistComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SearchbarArtistComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SearchbarArtistComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
