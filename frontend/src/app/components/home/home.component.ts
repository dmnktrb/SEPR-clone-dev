import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { SearchbarEventsComponent } from 'src/app/components/events/upcomingEvents/searchbar/searchbar-events/searchbar-events.component';
import { Router, RouterLink } from '@angular/router';
import { CommonModule, NgClass, NgFor, NgIf } from '@angular/common';
import { searchEventDto } from 'src/app/dtos/searchEventDto';
import { EventService } from 'src/app/services/event.service';
import { EventDto, EventInfoDto } from 'src/app/dtos/eventDto';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],

  standalone: false,

})
export class HomeComponent implements OnInit {

  constructor(public authService: AuthService, public service: EventService, private router: Router) { }

  searchbarEventComponent?: SearchbarEventsComponent;


  searchEventDto: searchEventDto = {
    title: "",
    duration: null,
    type: "Concert",
    content: " null",
  };

  // Array to store image URLs formatted for display
  images: string[] = [];

  currentData: any[] = [];

  featuredEvents: EventInfoDto[] = [];

  imagesForFeaturedEvents: string[] = [];

  ngOnInit() {
    this.fetchData();
  }

  extractImagesFromCurrentData(data: any) {
    this.images = [];

    const imageUrls: string[] = data.imageUrls || [];
    const mediaTypes: (string | null)[] = data.mediaType || [];
    if (imageUrls.length === 0) {
      return;
    }
    for (let i = 0; i < 12; i++) {
      const index = i % imageUrls.length;
      const base64Str = imageUrls[index];
      const type = mediaTypes[index] || 'jpeg';
      const dataUrl = `data:image/${type};base64,${base64Str}`;
      this.images.push(dataUrl);
    }
  }

  extractImagesFromFeaturedEvents(events: EventInfoDto[]) {
  this.imagesForFeaturedEvents = [];

  if (!events || events.length === 0) {
    return;
  }

  for (let i = 0; i < events.length; i++) {
    const event = events[i];


    const base64Str = event.image || '';
    const type = event.mediaType || 'jpeg';

    if (!base64Str) {
      this.imagesForFeaturedEvents.push('');
      continue;
    }

    const dataUrl = `data:image/${type};base64,${base64Str}`;
    this.imagesForFeaturedEvents.push(dataUrl);
    
  }
}




  categories = ['Theater', 'Opera', 'Concert', 'Festival'];
  selectedCategory: string | null = null;
  searchText: string = '';

  selectCategory(category: string) {
    this.selectedCategory = category === this.selectedCategory ? null : category;
  }

  onSubmit(): void {
    this.searchEventDto.title = this.searchText;
    this.searchEventDto.type = this.selectedCategory ?? 'Concert';
    console.log('Text:', this.searchEventDto.title);
    console.log('Kategorie:', this.searchEventDto.type);
    this.onSearchGeneral();
  }

  onSearchGeneral() {
    this.searchbarEventComponent.searchEvents().subscribe({
      next: (events) => {
        console.log("Events", events);
      },
      error: (err) => {
        console.error("Events search failed", err);
      },
    });
  }



  fetchData() {
    this.service.getTop10EventsByMonth("May", "All").subscribe({
      next: (data) => {
        this.currentData = data;
        console.log('Fetched data:', this.currentData);
        this.extractImagesFromCurrentData(this.currentData);
        this.fetchFeaturedEvents(this.currentData);
        console.log('Extracted images:', this.images);

      },
      error: (error) => {
        console.error('Error fetching data:', error);
      }
    });
  }

  goToEvent(event: { id: string }) {
    this.router.navigate(['/events', event.id]);
  }

  getImagesForColumn(colIndex: number): string[] {
    const colCount = 3;
    const totalImages = this.images.length;
    const itemsPerCol = Math.ceil(totalImages / colCount);

    const startIndex = colIndex * itemsPerCol;
    const endIndex = Math.min(startIndex + itemsPerCol, totalImages);

    return this.images.slice(startIndex, endIndex);
  }



  fetchFeaturedEvents(data: any) {
    const randomIds = this.getFeaturedEvents(data);
    this.featuredEvents = [];
    let loadedCount = 0;

    randomIds.forEach(id => {
      this.service.getEventInfoDtoById(id).subscribe({
        next: (infoDto: EventInfoDto) => {
          this.featuredEvents.push(infoDto);
          loadedCount++;
          if (loadedCount === randomIds.length) {
            console.log('Alle features loaded:', this.featuredEvents);
          }
        },
        error: (err) => {
          console.error('Error at loading EventInfoDto:', err);
          loadedCount++;
          if (loadedCount === randomIds.length) {
            console.log('All features loaded (with errors):', this.featuredEvents);
          }
        }
      });
    });
  }


  getFeaturedEvents(data: any): number[] {
    if (!data || !Array.isArray(data.eventIds) || data.eventIds.length === 0) {
      return [];
    }

    const eventIdsCopy = [...data.eventIds];

    for (let i = eventIdsCopy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [eventIdsCopy[i], eventIdsCopy[j]] = [eventIdsCopy[j], eventIdsCopy[i]];
    }

    return eventIdsCopy.slice(0, 3);
  }

}
