import { Inject, Injectable, Injector, TemplateRef, ViewContainerRef } from "@angular/core";
import { ModalComponent } from "./modal.component";
import { DOCUMENT } from "@angular/common";
import { Observable, Subject } from "rxjs";

@Injectable({
    providedIn: 'root'
})
export class ModalService {

    private modalNotifier?: Subject<string>;

    constructor(
        private viewContainerRef: ViewContainerRef,
        private injector: Injector,
        @Inject(DOCUMENT) private document: Document
    ) {

    }

    /**
     * Create modal component, inject to the body and render.
     * 
     * Example of use:
     * Add providers: [ModalService] in providers section inside @Component annotation, make constructor injection.
     * openModal(template: TemplateRef<any>): void { 
     *     this.modalService.open(template, {size: 'md', title: 'Sensor Form', showSubmit: false})
    .*     subscribe((action) => console.log(action));
     * }
     * @param content ng-template for open as modal window content. Templates are not rendered by default.
     * @param options parameters for styling modal window.
     */
    open(content: TemplateRef<any>, options?: { size?: string, title?: string, showSubmit?: boolean }): Observable<string> {
        const contentViewRef = content.createEmbeddedView(null);
        const modalComponentRef = this.viewContainerRef.createComponent(ModalComponent, 
            { injector: this.injector, projectableNodes: [contentViewRef.rootNodes] }
        );

        modalComponentRef.instance.size = options?.size ?? 'md';
        modalComponentRef.instance.title = options?.title ?? '';
        modalComponentRef.instance.showSubmit = options?.showSubmit ?? true;
        modalComponentRef.instance.closeEvent.subscribe(() => this.closeModal());
        modalComponentRef.instance.submitEvent.subscribe(() => this.submitModal());
        // will call ngOnInit
        modalComponentRef.hostView.detectChanges();

        // attach DOM element inside body
        this.document.body.appendChild(modalComponentRef.location.nativeElement);

        this.modalNotifier = new Subject();

        return this.modalNotifier.asObservable();

    }

    closeModal(): void {
        this.modalNotifier?.complete();
    }

    submitModal(): void {
        this.modalNotifier?.next('confirm');
        this.closeModal();
    }
}