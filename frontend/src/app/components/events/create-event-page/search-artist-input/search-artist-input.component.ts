import { CommonModule } from '@angular/common';
import { Component, ElementRef, EventEmitter, Output, ViewChild } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged, filter, Subject, takeUntil } from 'rxjs';
import { SearchArtistDto } from 'src/app/dtos/searchArtistDto';
import { artistSearchService } from 'src/app/services/artistsSearch.service';

@Component({
  selector: 'app-search-artist-input',
  imports: [CommonModule,
    ReactiveFormsModule
  ],
  templateUrl: './search-artist-input.component.html',
  styleUrl: './search-artist-input.component.css'
})
export class SearchArtistInputComponent {
  @Output() artistSelected = new EventEmitter<SearchArtistDto>();
  @ViewChild('searchInput') searchInput!: ElementRef;
  
  searchControl = new FormControl('');
  filteredArtists: SearchArtistDto[] = [];
  showResults = false;
  searchFilter: SearchArtistDto = {
    firstname: '',
    lastname: '',
    artistname: ''
  }
  
  private destroy$ = new Subject<void>();

  constructor(private artistSearchService: artistSearchService) {}

  ngOnInit(): void {
    this.searchControl.valueChanges.pipe(
      takeUntil(this.destroy$),
      debounceTime(300),
      distinctUntilChanged(),
      filter(value => !!value)
    ).subscribe(value => {
      if (value) {
        this.searchArtists(value);
      } else {
        this.filteredArtists = [];
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onFocus(): void {
    if (this.searchControl.value) {
      this.showResults = true;
    }
  }

  onBlur(): void {
    // Small delay to allow click event to fire on the results
    setTimeout(() => {
      this.showResults = false;
    }, 150);
  }

  clearSearch(): void {
    this.searchControl.setValue('');
    this.filteredArtists = [];
    this.searchInput.nativeElement.focus();
  }

  searchArtists(query: string): void {
  
    
    // Try to split the query into firstname and lastname
    const nameParts = query.trim().split(' ');
    if (nameParts.length > 1) {
      this.searchFilter.firstname = nameParts[0];
      this.searchFilter.lastname = nameParts.slice(1).join(' ');
    }
    
    // Also search by artist name
    this.searchFilter.artistname = query;
    
    this.artistSearchService.getMatchingArtists(this.searchFilter)
      .subscribe(results => {
        this.filteredArtists = results;
        this.showResults = true;
      });
  }

  selectArtist(artist: SearchArtistDto): void {
    this.artistSelected.emit(artist);
    this.searchControl.setValue('');
    this.filteredArtists = [];
  }
}
