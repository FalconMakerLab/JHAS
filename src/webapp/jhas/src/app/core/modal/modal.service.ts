import { Component, ComponentRef, Inject, Injectable, Injector, TemplateRef, ViewContainerRef } from "@angular/core";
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
     * @param content ng-template for open as modal window content. Templates are not rendered by default.
     * @param options parameters for styling modal window.
     */
    open(content: TemplateRef<any>, options?: { size?: string, title?: string }): Observable<string> {
        const contentViewRef = content.createEmbeddedView(null);
        const modalComponentRef = this.viewContainerRef.createComponent(ModalComponent, 
            { injector: this.injector, projectableNodes: [contentViewRef.rootNodes] }
        );

        modalComponentRef.instance.size = options?.size;
        modalComponentRef.instance.title = options?.title;
        modalComponentRef.instance.closeEvent.subscribe(() => this.closeModal());
        modalComponentRef.instance.submitEvent.subscribe(() => this.submitModal());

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