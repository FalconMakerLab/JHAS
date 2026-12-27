import {fakeAsync, TestBed, tick} from '@angular/core/testing';
import {ToastComponent} from './toast.component';
import {ToastService} from './toast.service';

describe('ToastComponent', () => {
  function show(error = false) {
    const fixture = TestBed.createComponent(ToastComponent);
    const service = TestBed.inject(ToastService);
    const toast = {title: 'Read', error, rows: [], more: 0, details: jasmine.createSpy()};
    service.show(toast);
    fixture.componentRef.setInput('toast', toast);
    fixture.detectChanges();
    return {service, toast, host: fixture.nativeElement as HTMLElement};
  }

  it('pauses the five second timer during hover and focus', fakeAsync(() => {
    const {host, service} = show();
    const panel = host.querySelector('.toast')!;
    tick(2000);
    panel.dispatchEvent(new PointerEvent('pointerenter', {pointerType: 'mouse'}));
    tick(5000);
    panel.dispatchEvent(new FocusEvent('focusin'));
    panel.dispatchEvent(new PointerEvent('pointerleave'));
    tick(5000);
    panel.dispatchEvent(new FocusEvent('focusout'));
    tick(2999);
    expect(service.toasts().length).toBe(1);
    tick(1);
    expect(service.toasts().length).toBe(0);
  }));

  it('leaves errors visible for nine seconds', fakeAsync(() => {
    const {service} = show(true);
    tick(8999);
    expect(service.toasts().length).toBe(1);
    tick(1);
    expect(service.toasts().length).toBe(0);
  }));

  it('dismisses only the clicked notification and opens details only from the preview', () => {
    const first = show();
    const second = show();
    first.host.querySelector<HTMLButtonElement>('.dismiss')!.click();
    expect(first.toast.details).not.toHaveBeenCalled();
    expect(first.service.toasts()).toEqual([second.toast]);
    second.host.querySelector<HTMLButtonElement>('.preview')!.click();
    expect(second.toast.details).toHaveBeenCalledTimes(1);
    expect(first.service.toasts()).toEqual([]);
  });
});
