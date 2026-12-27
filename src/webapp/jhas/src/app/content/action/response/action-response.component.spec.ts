import {TestBed} from '@angular/core/testing';
import {ActionResponseComponent} from './action-response.component';
import {parseReadings} from './action-response-parser';

describe('Action response details', () => {
  const body = Array.from({length: 50}, (_, i) => ({name: 'reading' + i, value: 'X'.repeat(150)}));
  const result = {title: 'Pico · Read', body, readings: parseReadings(body), error: false};

  it('copies the complete JSON and exposes it for manual copying when clipboard access fails', async () => {
    const fixture = TestBed.createComponent(ActionResponseComponent);
    fixture.componentRef.setInput('response', result);
    fixture.detectChanges();
    const copy = spyOn(navigator.clipboard, 'writeText').and.resolveTo();
    await fixture.componentInstance.copy();
    expect(copy).toHaveBeenCalledOnceWith(JSON.stringify(body, null, 2));
    copy.and.rejectWith(new Error('Clipboard unavailable'));
    await fixture.componentInstance.copy();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('pre').textContent).toBe(JSON.stringify(body, null, 2));
  });

  it('shows all values, switches to the complete JSON and closes via Escape', () => {
    const fixture = TestBed.createComponent(ActionResponseComponent);
    fixture.componentRef.setInput('response', result);
    fixture.detectChanges();
    const host: HTMLElement = fixture.nativeElement;
    const dialog = host.querySelector('dialog')!;
    expect(dialog.open).toBeTrue();
    expect(host.querySelectorAll('dd').length).toBe(body.length);
    host.querySelectorAll<HTMLButtonElement>('.views button')[1].click();
    fixture.detectChanges();
    expect(host.querySelector('pre')!.textContent).toBe(JSON.stringify(body, null, 2));
    const closed = jasmine.createSpy();
    fixture.componentInstance.closed.subscribe(closed);
    dialog.dispatchEvent(new Event('cancel', {cancelable: true}));
    expect(dialog.open).toBeFalse();
    expect(closed).toHaveBeenCalledTimes(1);
  });

  it('keeps both close controls visible on a 320px phone while the readings scroll', () => {
    const frame = document.createElement('iframe');
    frame.width = '320';
    frame.height = '568';
    document.body.appendChild(frame);
    try {
      const fixture = TestBed.createComponent(ActionResponseComponent);
      fixture.componentRef.setInput('response', result);
      const doc = frame.contentDocument!;
      doc.body.appendChild(fixture.nativeElement);
      fixture.detectChanges();
      document.head.querySelectorAll('style').forEach(style => doc.head.appendChild(style.cloneNode(true)));
      const sheet = doc.querySelector<HTMLElement>('.modal')!;
      sheet.style.animation = 'none';
      expect(sheet.getBoundingClientRect().bottom).toBeCloseTo(568, 0);
      expect(sheet.offsetHeight).toBeLessThanOrEqual(Math.ceil(568 * 0.85));
      const content = doc.querySelector<HTMLElement>('.modal-content')!;
      expect(content.scrollHeight).toBeGreaterThan(content.clientHeight);
      content.scrollTop = content.scrollHeight;
      for (const selector of ['.modal-close', '.modal-footer button:last-child']) {
        const rect = doc.querySelector(selector)!.getBoundingClientRect();
        expect(rect.left).toBeGreaterThanOrEqual(0);
        expect(rect.right).toBeLessThanOrEqual(320);
        expect(rect.top).toBeGreaterThanOrEqual(0);
        expect(rect.bottom).toBeLessThanOrEqual(568);
        expect(rect.width).toBeGreaterThanOrEqual(44);
        expect(rect.height).toBeGreaterThanOrEqual(44);
      }
      doc.querySelector<HTMLButtonElement>('.modal-close')!.click();
      expect(doc.querySelector('dialog')!.open).toBeFalse();
    } finally {
      frame.remove();
    }
  });
});
