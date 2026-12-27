import {Component, inject, TemplateRef, ViewChild} from '@angular/core';
import {TestBed} from '@angular/core/testing';
import {ModalService} from './modal.service';

@Component({
  standalone: true,
  providers: [ModalService],
  template: '<ng-template #content let-name="name"><p>Delete {{ name }}?</p></ng-template>'
})
class HostComponent {
  @ViewChild('content') content!: TemplateRef<unknown>;
  readonly service = inject(ModalService);
}

describe('ModalService', () => {
  it('releases the dialog on backdrop click and only confirms on submit', () => {
    const fixture = TestBed.createComponent(HostComponent);
    fixture.detectChanges();
    const host = fixture.componentInstance;
    const next = jasmine.createSpy();
    const complete = jasmine.createSpy();
    function open() {
      host.service.open(host.content, {title: 'Delete', context: {name: 'Pico'}}).subscribe({next, complete});
      fixture.detectChanges();
      return document.querySelector('dialog[open]') as HTMLDialogElement;
    }

    const dialog = open();
    expect(dialog.textContent).toContain('Delete Pico?');
    dialog.click();
    expect(next).not.toHaveBeenCalled();
    expect(complete).toHaveBeenCalledTimes(1);
    expect(dialog.isConnected).toBeFalse();
    open().querySelector<HTMLButtonElement>('.confirm')!.click();
    expect(next).toHaveBeenCalledOnceWith('confirm');
    expect(complete).toHaveBeenCalledTimes(2);
    expect(document.querySelector('dialog[open]')).toBeNull();
  });
});
