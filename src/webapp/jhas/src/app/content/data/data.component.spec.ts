import {HttpResponse} from '@angular/common/http';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {provideRouter} from '@angular/router';
import {of} from 'rxjs';
import {DataComponent} from './data.component';
import {readingDateLabel} from './reading-format';
import {SensorDataBucketService} from './sensor-data-bucket.service';

describe('DataComponent sample rows', () => {
  let fixture: ComponentFixture<DataComponent>;
  let page: HTMLElement;
  const load = jasmine.createSpy('getSensorDataBucket');
  const early = '2026-12-06T11:00:02.499Z';
  const late = '2026-12-06T11:06:05.217Z';

  beforeEach(() => {
    load.calls.reset();
    load.and.returnValue(of(new HttpResponse({body: [
      {startDate: early, unitOfMeasureShortcut: 'C', sensorDataList: [
        {value: 7, readingDate: late, dateOfSave: late},
        {value: -1.25, readingDate: early, dateOfSave: late}
      ]},
      {startDate: '2026-12-06T12:00:00Z'}
    ]})));
    TestBed.configureTestingModule({
      imports: [DataComponent],
      providers: [provideRouter([]), {
        provide: SensorDataBucketService, useValue: {getSensorDataBucket: load}
      }]
    });
    fixture = TestBed.createComponent(DataComponent);
    fixture.componentRef.setInput('sensorName', 'Greenhouse Temp');
    fixture.detectChanges();
    page = fixture.nativeElement;
  });

  function click(selector: string): void {
    page.querySelector<HTMLElement>(selector)!.click();
    fixture.detectChanges();
  }

  it('opens from any summary cell and shows readings in chronological order', () => {
    expect(page.querySelector('app-sample-list')).toBeNull();
    click('.average-cell');
    const times = page.querySelectorAll('time');
    expect(Array.from(times, t => t.dateTime)).toEqual([early, late]);
    expect(times[0].textContent).toMatch(/\d\d:\d\d:02/);
    const values = page.querySelectorAll('app-sample-list td:last-child');
    expect(Array.from(values, v => v.textContent?.trim())).toEqual(['-1,25 °C', '7,0 °C']);
    expect(load).toHaveBeenCalledTimes(1);
  });

  it('toggles hours independently and handles missing samples', () => {
    click('.hour-cell');
    click('tbody:last-child > .bucket-row button');
    expect(page.querySelectorAll('app-sample-list').length).toBe(2);
    const button = page.querySelector('.hour-cell')!;
    expect(button.getAttribute('aria-expanded')).toBe('true');
    click('.hour-cell');
    expect(button.getAttribute('aria-expanded')).toBe('false');
    expect(page.querySelectorAll('app-sample-list').length).toBe(1);
    expect(page.textContent).toContain('No samples available');
  });

  it('collapses the rows when filtering or switching sensors', () => {
    click('.hour-cell');
    click('button[type=submit]');
    expect(page.querySelector('app-sample-list')).toBeNull();
    click('.hour-cell');
    fixture.componentRef.setInput('sensorName', 'Outside');
    fixture.detectChanges();
    expect(page.querySelector('app-sample-list')).toBeNull();
  });

  it('shows the chosen measurement in Polish and keeps the hour open after closing', async () => {
    click('.hour-cell');
    click('app-sample-list button');
    const dialog = page.querySelector('dialog')!;
    expect(dialog.open).toBeTrue();
    expect(dialog.querySelector('svg text')?.textContent).toBe('Greenhouse Temp');
    expect(dialog.querySelector('.value')?.textContent?.trim()).toBe('-1,25 °C');
    expect(dialog.querySelector('svg text:last-child')?.textContent).toBe('6 grudnia 2026, godz. 12:00');
    const closed = new Promise<void>(resolve => dialog.addEventListener('close', () => resolve()));
    click('dialog button');
    await closed;
    fixture.detectChanges();
    expect(page.querySelector('dialog')).toBeNull();
    expect(page.querySelector('.hour-cell')?.getAttribute('aria-expanded')).toBe('true');

    click('app-sample-list tr:last-child button');
    expect(page.querySelector('dialog .value')?.textContent?.trim()).toBe('7,0 °C');
    click('dialog');
    expect(page.querySelector('dialog')?.open).toBeFalse();
    expect(load).toHaveBeenCalledTimes(1);
  });

  it('uses Warsaw summer time across midnight', () => {
    expect(readingDateLabel('2026-06-30T22:05:00Z')).toBe('1 lipca 2026, godz. 00:05');
  });

  function editCaption(name: string): void {
    const input = page.querySelector<HTMLInputElement>('dialog input')!;
    input.value = name;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  it('copies the edited caption and falls back to the sensor name for blank input', async () => {
    const write = spyOn(navigator.clipboard, 'writeText').and.resolveTo();
    click('.hour-cell');
    click('app-sample-list button');
    editCaption(' Cieplarnia ');
    click('.actions button');
    await fixture.whenStable();
    expect(write).toHaveBeenCalledWith('Cieplarnia\nTemperatura: -1,25 °C\n6 grudnia 2026, godz. 12:00');
    editCaption('  ');
    expect(page.querySelector('dialog svg text')?.textContent).toBe('Greenhouse Temp');
  });

  it('selects the text for manual copying when clipboard access fails', async () => {
    spyOn(navigator.clipboard, 'writeText').and.rejectWith(new Error('Denied'));
    click('.hour-cell');
    click('app-sample-list button');
    click('.actions button');
    await fixture.whenStable();
    const manual = page.querySelector('textarea')!;
    expect(manual.hidden).toBeFalse();
    expect(manual.value).toContain('-1,25 °C');
    expect(manual.selectionStart).toBe(0);
    expect(manual.selectionEnd).toBe(manual.value.length);
  });

  it('downloads the edited banner as a rendered 1080 × 360 PNG', async () => {
    let capture!: (link: HTMLAnchorElement) => void;
    const download = new Promise<HTMLAnchorElement>(resolve => capture = resolve);
    spyOn(HTMLAnchorElement.prototype, 'click').and.callFake(function(this: HTMLAnchorElement) {
      capture(this);
    });
    click('.hour-cell');
    click('app-sample-list button');
    editCaption('Grządka & tunel');
    expect(page.querySelector('dialog svg text')?.textContent).toBe('Grządka & tunel');
    click('.download');
    const link = await download;
    expect(link.download).toBe('grzadka-tunel_2026-12-06_12-00-02.png');
    expect(link.href).toMatch(/^data:image\/png;base64,/);
    const image = new Image();
    image.src = link.href;
    await image.decode();
    expect([image.width, image.height]).toEqual([1080, 360]);
    const canvas = document.createElement('canvas');
    canvas.width = image.width;
    canvas.height = image.height;
    const context = canvas.getContext('2d')!;
    context.drawImage(image, 0, 0);
    const pixels = context.getImageData(300, 120, 480, 110).data;
    expect(pixels.some((channel, i) => i % 4 === 0 && channel > 240)).toBeTrue();
  });
});
