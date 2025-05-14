import {
  Component,
  OnInit,
  AfterViewInit,
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { NewsPageService } from 'src/app/services/news-page.service';
import { NewsPage } from 'src/app/dtos/newsPage';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

import { Carousel } from 'flowbite';
import type { CarouselItem, CarouselOptions, CarouselInterface } from 'flowbite';
import type { InstanceOptions } from 'flowbite';

@Component({
  selector: 'app-newsdetailpage',
  templateUrl: './newsdetailpage.component.html',
  styleUrls: ['./newsdetailpage.component.scss'],
  standalone: true,
  imports: [CommonModule, RouterModule],
})
export class DetailedNewsComponent implements OnInit, AfterViewInit {
  newsPage?: NewsPage;

  constructor(
    private route: ActivatedRoute,
    private newsPageService: NewsPageService
  ) { }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.newsPageService.getNewsPageById(id).subscribe({
        next: (data) => (this.newsPage = data),
        error: (err) => console.error('Error loading newspage', err),
      });
    }
  }

  ngAfterViewInit(): void { 
    const carouselElement = document.getElementById('carousel-example');

    if (!carouselElement) return;

    const items: CarouselItem[] = [0, 1, 2, 3].map((i) => ({
      position: i,
      el: document.getElementById(`carousel-item-${i + 1}`),
    }));

    const options: CarouselOptions = {
      defaultPosition: 1,
      interval: 3000,
      indicators: {
        activeClasses: 'bg-white dark:bg-gray-800',
        inactiveClasses:
          'bg-white/50 dark:bg-gray-800/50 hover:bg-white dark:hover:bg-gray-800',
        items: [0, 1, 2, 3].map((i) => ({
          position: i,
          el: document.getElementById(`carousel-indicator-${i + 1}`),
        })),
      },
      onNext: () => console.log('next slider item is shown'),
      onPrev: () => console.log('previous slider item is shown'),
      onChange: () => console.log('new slider item has been shown'),
    };

    const instanceOptions: InstanceOptions = {
      id: 'carousel-example',
      override: true,
    };

    const carousel: CarouselInterface = new Carousel(
      carouselElement,
      items,
      options,
      instanceOptions
    );

    carousel.cycle();

    const $prevButton = document.getElementById('data-carousel-prev');
    const $nextButton = document.getElementById('data-carousel-next');

    $prevButton?.addEventListener('click', () => carousel.prev());
    $nextButton?.addEventListener('click', () => carousel.next());
  }
}
