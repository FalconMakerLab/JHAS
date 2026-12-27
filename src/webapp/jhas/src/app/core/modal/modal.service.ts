import {Injectable, TemplateRef, ViewContainerRef} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {ModalComponent} from './modal.component';

@Injectable()
export class ModalService {
  constructor(private viewContainerRef: ViewContainerRef) {}

  open(content: TemplateRef<any>, options?: {
    size?: string;
    title?: string;
    showSubmit?: boolean;
    context?: any;
  }): Observable<string> {
    const result = new Subject<string>();
    const view = this.viewContainerRef.createEmbeddedView(content, options?.context ?? {});
    const modal = this.viewContainerRef.createComponent(ModalComponent, {
      projectableNodes: [view.rootNodes]
    });
    modal.instance.title = options?.title ?? '';
    modal.instance.showSubmit = options?.showSubmit ?? true;
    modal.onDestroy(() => {
      view.destroy();
      result.complete();
    });
    modal.instance.closeEvent.subscribe(() => modal.destroy());
    modal.instance.submitEvent.subscribe(() => {
      result.next('confirm');
      modal.destroy();
    });
    modal.changeDetectorRef.detectChanges();
    return result.asObservable();
  }
}
