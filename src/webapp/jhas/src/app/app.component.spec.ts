import {TestBed} from '@angular/core/testing';
import {provideHttpClient} from '@angular/common/http';
import {HttpTestingController, provideHttpClientTesting} from '@angular/common/http/testing';
import {environment} from '../environments/environment';
import {AppComponent} from './app.component';
import {ActivatedRoute, RouterOutlet} from '@angular/router';
import {NavBarComponent} from './core/nav-bar/nav-bar.component';
import {FooterComponent} from './core/footer/footer.component';
import {of} from 'rxjs';

describe('AppComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppComponent, RouterOutlet, NavBarComponent, FooterComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {},
            params: of({}),
            queryParams: of({}),
            fragment: of(null),
            data: of({}),
            url: of([])
          }
        }
      ]
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('keeps individual toast snapshots and opens their details without another HTTP call', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const host: HTMLElement = fixture.nativeElement;
    const http = TestBed.inject(HttpTestingController);
    const execution = fixture.componentInstance.execution;
    const action = {id: 'pico', action: 'Read', sensorName: 'Room'};
    for (const value of [0, 1]) {
      execution.execute(action);
      http.expectOne({method: 'PUT', url: environment.API_URL + '/sensor-action/execute/pico'})
        .flush([{name: 'temperature', value}]);
      fixture.detectChanges();
    }

    expect(host.querySelector('dialog')).toBeNull();
    const previews = host.querySelectorAll<HTMLButtonElement>('.preview');
    expect(previews.length).toBe(2);
    previews[1].click();
    fixture.detectChanges();
    expect(host.querySelector('dialog dd')!.textContent).toBe('0');
    expect(execution.lastResponse(action.id)?.readings[0].value).toBe('1');
    host.querySelector<HTMLButtonElement>('.modal-footer button:last-child')!.click();
    fixture.detectChanges();
    expect(host.querySelector('dialog')).toBeNull();
    http.verify();
  });
});
