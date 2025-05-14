import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ChartComponente } from './chart.component';

describe('TopSoldComponent', () => {
  let component: ChartComponente;
  let fixture: ComponentFixture<ChartComponente>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChartComponente]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ChartComponente);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
