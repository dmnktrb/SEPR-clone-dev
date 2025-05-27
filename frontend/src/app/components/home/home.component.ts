import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  OnInit,
  Directive
} from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { SearchbarEventsComponent } from 'src/app/components/events/upcomingEvents/searchbar/searchbar-events/searchbar-events.component';
import { Router } from '@angular/router';
import { searchEventDto } from 'src/app/dtos/searchEventDto';
import { EventService } from 'src/app/services/event.service';
import { EventDto, EventInfoDto } from 'src/app/dtos/eventDto';
import { NewsPageService } from 'src/app/services/news-page.service';
import { NewsPage } from 'src/app/dtos/newsPage';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: false,
})
export class HomeComponent implements OnInit, AfterViewInit, OnDestroy {
  constructor(
    public authService: AuthService,
    public service: EventService,
    private router: Router,
    private newsservice: NewsPageService
  ) { }

  searchbarEventComponent?: SearchbarEventsComponent;

  randomNewsPages: NewsPage[] = [];

  searchEventDto: searchEventDto = {
    title: '',
    duration: null,
    type: '',
    content: ' null',
  };

  images: string[] = [];
  currentData: any[] = [];
  featuredEvents: EventInfoDto[] = [];
  imagesForFeaturedEvents: string[] = [];

  ngOnInit() {
    this.fetchData();
    this.fetchRandomNewsPages();
  }

  ngAfterViewInit() {
    setTimeout(() => {
      if ((window as any).scrollAnimationManager) {
        (window as any).scrollAnimationManager.reinitialize();
      }
    }, 100);
  }

  ngOnDestroy() {
    if ((window as any).scrollAnimationManager) {
      (window as any).scrollAnimationManager.destroy();
    }
  }

  extractImagesFromCurrentData(data: any) {
    this.images = [];
    const imageUrls: string[] = data.imageUrls || [];
    const mediaTypes: (string | null)[] = data.mediaType || [];
    if (imageUrls.length === 0) return;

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

    if (!events || events.length === 0) return;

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

  fetchRandomNewsPages() {
    this.newsservice.getNewspageSimpleNonDraft().subscribe({
      next: (newsPages: NewsPage[]) => {
        if (!newsPages || newsPages.length === 0) return;
        const shuffled = [...newsPages].sort(() => 0.5 - Math.random());
        this.randomNewsPages = shuffled.slice(0, 3);
        console.log('Random News:', this.randomNewsPages);
      },
      error: (err) => {
        console.error('Failed to fetch news pages:', err);
      },
    });
  }

  goToNews(id: number) {
    this.router.navigate(['/newspages', id]);
  }

  categories = ['Theater', 'Opera', 'Concert', 'Festival'];
  selectedCategory: string = this.categories[0];
  searchText: string = '';
1
  selectCategory(category: string) {
    this.selectedCategory = category === this.selectedCategory ? null : category;
  }

  onSubmit(): void {
    this.searchEventDto.title = this.searchText;
    this.searchEventDto.type = this.selectedCategory;
    const queryParams = {
      event: true,
      title: this.searchText,
      type: this.selectedCategory
    };
    this.router.navigate(['/events'], { fragment: 'events', queryParams });

    this.searchEventDto.title = '';
    this.searchEventDto.type = '';
  }



  fetchData() {
    this.service.getTop10EventsByMonth('May', 'All').subscribe({
      next: (data) => {
        this.currentData = data;
        this.extractImagesFromCurrentData(this.currentData);
        this.fetchFeaturedEvents(this.currentData);
      },
      error: (error) => {
        console.error('Error fetching data:', error);
      },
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

    randomIds.forEach((id) => {
      this.service.getEventInfoDtoById(id).subscribe({
        next: (infoDto: EventInfoDto) => {
          this.featuredEvents.push(infoDto);
          loadedCount++;
          if (loadedCount === randomIds.length) {
            this.extractImagesFromFeaturedEvents(this.featuredEvents);
          }
        },
        error: (err) => {
          console.error('Error at loading EventInfoDto:', err);
          loadedCount++;
        },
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
