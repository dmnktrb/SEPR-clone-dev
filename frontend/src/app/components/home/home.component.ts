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
import { searchEventDto } from 'src/app/dtos/events';
import { EventService } from 'src/app/services/event.service';
import { EventDto, EventInfoDto } from 'src/app/dtos/events';
import { NewsPageService } from 'src/app/services/news-page.service';
import { NewsPage } from 'src/app/dtos/newsPage';
import { MerchProductService } from 'src/app/services/merchproduct.service';
import { mapToMerchInfoDtoWithPicture, MerchInfoDto, MerchInfoDtoWithPicture } from "../../dtos/merchProduct";
import { ToastrService } from "ngx-toastr";

interface EventWithImage {
  event: EventInfoDto;
  imageUrl: string;
}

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
    private newsservice: NewsPageService,
    private toastr: ToastrService,
    private merchService: MerchProductService,
  ) { }

  randomNewsPages: NewsPage[] = [];

  searchEventDto: searchEventDto = {
    title: '',
    duration: null,
    type: '',
    content: ' null',
  };

  /**
   * Array containing the URLs of the images for display.
   */
  images: string[] = [];

  /**
   * The data currently displayed
   */
  currentData: any[] = [];

  /**
   * A list of events used to promote them further by displaying them in the homepage.
   */
  featuredEvents: EventInfoDto[] = [];

  /**
   * Array containing the URLs of the images for display of the featured events.
   */
  imagesForFeaturedEvents: string[] = [];

  /**
   * Array containing events with their corresponding images for the carousel
   */
  eventsWithImages: EventWithImage[] = [];

  categories = ['Theater', 'Opera', 'Concert', 'Festival'];
  selectedCategory: string = this.categories[0];
  searchText: string = '';

  merchListNoPicture: MerchInfoDto[] = [];
  merchList: MerchInfoDtoWithPicture[] = [];
  randomMerchList = [];

  ngOnInit() {
    this.fetchData();
    this.fetchRandomNewsPages();
    this.loadData()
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

  /**
   * Method to extract images from the data and create events with images array.
   * Saves them as URLS and maps them to their corresponding events.
   *
   * @param data the data fetched from the backend.
   */
  extractImagesFromCurrentData(data: any) {
    this.images = [];
    this.eventsWithImages = [];
    
    const imageUrls: string[] = data.imageUrls || [];
    const mediaTypes: (string | null)[] = data.mediaType || [];
    const eventIds: number[] = data.eventIds || [];
    
    if (imageUrls.length === 0) return;

    // Create a mapping of images to events with eventId stored
    const imageEventPairs: { imageUrl: string, eventId: number }[] = [];
    
    for (let i = 0; i < imageUrls.length && i < eventIds.length; i++) {
      const base64Str = imageUrls[i];
      const type = mediaTypes[i] || 'jpeg';
      const dataUrl = `data:image/${type};base64,${base64Str}`;
      const eventId = eventIds[i];
      
      imageEventPairs.push({ imageUrl: dataUrl, eventId });
    }

    // Create 12 images by repeating the pattern
    for (let i = 0; i < 12; i++) {
      const index = i % imageEventPairs.length;
      const pair = imageEventPairs[index];
      this.images.push(pair.imageUrl);
      
      // Store eventId so we can find the event later
      this.eventsWithImages.push({
        event: { id: pair.eventId } as EventInfoDto, // Store at least the ID
        imageUrl: pair.imageUrl
      });
    }
  }

  /**
   * Method to extract images from the featured Events.
   * Saves them as base64 String.
   *
   * @param events a list containing information about the events.
   */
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
    
    // Update eventsWithImages with proper event info
    this.updateEventsWithImages();
  }

  /**
   * Updates the eventsWithImages array with proper event information
   */
  updateEventsWithImages() {
    for (let i = 0; i < this.eventsWithImages.length; i++) {
      const eventId = this.eventsWithImages[i].event?.id;
      if (eventId) {
        const fullEventInfo = this.featuredEvents.find(event => event.id === eventId);
        if (fullEventInfo) {
          this.eventsWithImages[i] = {
            ...this.eventsWithImages[i],
            event: fullEventInfo
          };
        }
      }
    }
  }

  /**
   * Returns events with images for a specific column in a 3-column layout.
   */
  getEventsForColumn(colIndex: number): EventWithImage[] {
    const colCount = 3;
    const totalItems = this.eventsWithImages.length;
    const itemsPerCol = Math.ceil(totalItems / colCount);
    const startIndex = colIndex * itemsPerCol;
    const endIndex = Math.min(startIndex + itemsPerCol, totalItems);
    return this.eventsWithImages.slice(startIndex, endIndex);
  }

  /**
   * Returns images for a specific column in a 3-column layout.
   */
  getImagesForColumn(colIndex: number): string[] {
    const colCount = 3;
    const totalImages = this.images.length;
    const itemsPerCol = Math.ceil(totalImages / colCount);
    const startIndex = colIndex * itemsPerCol;
    const endIndex = Math.min(startIndex + itemsPerCol, totalImages);
    return this.images.slice(startIndex, endIndex);
  }

  /**
   * Handles click on carousel image and navigates to event detail
   */
  onCarouselImageClick(eventWithImage: EventWithImage) {
    if (eventWithImage.event && eventWithImage.event.id) {
      this.router.navigate(['/events'], { queryParams: { id: eventWithImage.event.id } });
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
    this.service.getTop10EventsByMonth('June', 'All').subscribe({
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

  fetchFeaturedEvents(data: any) {
    // Get all event IDs instead of just 3 random ones
    const allEventIds = data.eventIds || [];
    this.featuredEvents = [];
    let loadedCount = 0;

    allEventIds.forEach((id) => {
      this.service.getEventInfoDtoById(id).subscribe({
        next: (infoDto: EventInfoDto) => {
          this.featuredEvents.push(infoDto);
          loadedCount++;
          if (loadedCount === allEventIds.length) {
            this.extractImagesFromFeaturedEvents(this.featuredEvents);
            this.updateEventsWithImages(); // Update the carousel events with full info
          }
        },
        error: (err) => {
          console.error('Error at loading EventInfoDto:', err);
          loadedCount++;
          if (loadedCount === allEventIds.length) {
            this.extractImagesFromFeaturedEvents(this.featuredEvents);
            this.updateEventsWithImages();
          }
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

  public loadData() {
    this.merchService.getAll().subscribe({
      next: (merchList) => {
        this.merchListNoPicture = merchList;
        this.loadImages();
        console.log(merchList);
      },
      error: (err) => {
        this.toastr.error(err.message);
      }
    });
  }

  getRandomMerchItems(count: number): void {
    const shuffled = [...this.merchList].sort(() => 0.5 - Math.random());
    this.randomMerchList = shuffled.slice(0, count);
  }

  loadImages() {
    this.merchList = [];
    if (this.merchListNoPicture) {
      let loaded = 0;
      const total = this.merchListNoPicture.length;

      this.merchListNoPicture.forEach(merch => {
        this.merchService.getImageBlob(merch.merchId).subscribe({
          next: (merchImage) => {
            const imageUrl = merchImage && merchImage.size > 0
              ? URL.createObjectURL(merchImage)
              : 'assets/no-image.svg';

            this.merchList.push(mapToMerchInfoDtoWithPicture(merch, imageUrl));
            loaded++;
            if (loaded === total) {
              this.getRandomMerchItems(4);
            }
          },
          error: () => {
            this.merchList.push(mapToMerchInfoDtoWithPicture(merch, 'https://ralfvanveen.com/wp-content/uploads/2021/06/Placeholder-_-Glossary.svg'));
            loaded++;
            if (loaded === total) {
              this.getRandomMerchItems(4);
            }
          }
        });
      });
    }
  }
}