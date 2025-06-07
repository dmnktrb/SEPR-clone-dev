import { CommonModule } from '@angular/common';
import { Component, ElementRef, EventEmitter, OnDestroy, OnInit, Output, ViewChild } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged, filter, Subject, takeUntil } from 'rxjs';
import { SearchArtistDto } from 'src/app/dtos/artist';
import { artistSearchService } from 'src/app/services/artistsSearch.service';

@Component({
  selector: 'app-search-artist-input',
  imports: [
    CommonModule,
    ReactiveFormsModule
  ],
  templateUrl: './search-artist-input.component.html',
  styleUrl: './search-artist-input.component.css'
})
export class SearchArtistInputComponent implements OnInit, OnDestroy {

  /**
   * Emit the selected artist back to the parent component
   */
  @Output() artistSelected = new EventEmitter<SearchArtistDto>();

  /**
   * Reference to the input element in the template for focusing/clearing
   */
  @ViewChild('searchInput') searchInput!: ElementRef;

  /**
   * Reactive form control to capture the user's input
   */
  searchControl = new FormControl('');

  /**
   * Array to hold the filtered list of artists returned from the service
   */
  filteredArtists: SearchArtistDto[] = [];

  /**
   * Flag to control visibility of the dropdown results
   */
  showResults = false;

  /**
   * DTO used as a filter when querying the backend service
   */
  searchFilter: SearchArtistDto = {
    firstname: '',
    lastname: '',
    artistname: ''
  };

  /**
   * Subject used to clean up subscriptions when the component is destroyed
   */
  private destroy$ = new Subject<void>();

  /**
   * Constructor for the component.
   *
   * @param artistSearchService the artistService used to query the backend.
   */
  constructor(private artistSearchService: artistSearchService) {}

  /**
   * Method runs on initialisation, listens to value changes on the search control, with debounce and filtering
   */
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

  /**
   * Signal completion to all subscriptions to avoid memory leaks
   */
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * When the input gains focus, display results if there's already a search term
   */
  onFocus(): void {
    if (this.searchControl.value) {
      this.showResults = true;
    }
  }

  /**
   * When the input loses focus, hide the results after a short delay
   * This delay allows clicks on the dropdown items to register before hiding
   */
  onBlur(): void {
    setTimeout(() => {
      this.showResults = false;
    }, 150);
  }

  /**
   * Clear the search input and reset the filtered list, then refocus the input
   */
  clearSearch(): void {
    this.searchControl.setValue('');
    this.filteredArtists = [];
    this.searchInput.nativeElement.focus();
  }

  /**
   * Perform the artist search by splitting the query into parts and calling the service
   */
  searchArtists(query: string): void {
    const nameParts = query.trim().split(' ');
    if (nameParts.length > 1) {
      this.searchFilter.firstname = nameParts[0];
      this.searchFilter.lastname = nameParts.slice(1).join(' ');
    }
    this.searchFilter.artistname = query;

    this.artistSearchService.getMatchingArtists(this.searchFilter)
      .subscribe(results => {
        this.filteredArtists = results;
        this.showResults = true;
      });
  }

  /**
   * When an artist from the list is selected, emit the event and reset the input
   */
  selectArtist(artist: SearchArtistDto): void {
    this.artistSelected.emit(artist);
    this.searchControl.setValue('');
    this.filteredArtists = [];
  }
}
