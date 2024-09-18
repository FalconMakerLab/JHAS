import { Component, ComponentRef, Inject, Injectable, Injector, TemplateRef, ViewContainerRef } from "@angular/core";
import { ModalComponent } from "./modal.component";
import { DOCUMENT } from "@angular/common";
import { Observable, Subject } from "rxjs";
import { FormGroup } from "@angular/forms";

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
    open(content: TemplateRef<any>, options?: { size?: string, title?: string, showSubmit?: boolean }, formGroup?: FormGroup): Observable<string> {
        debugger;
        const contentViewRef = content.createEmbeddedView({customFormGroup: formGroup});
        const modalComponentRef = this.viewContainerRef.createComponent(ModalComponent, 
            { injector: this.injector, projectableNodes: [contentViewRef.rootNodes] }
        );

        modalComponentRef.instance.size = options?.size ?? 'md';
        modalComponentRef.instance.title = options?.title ?? '';
        modalComponentRef.instance.showSubmit = options?.showSubmit ?? true;
        modalComponentRef.instance.closeEvent.subscribe(() => this.closeModal());
        modalComponentRef.instance.submitEvent.subscribe(() => this.submitModal());
        if(formGroup) {
            modalComponentRef.instance.customFormGroup = formGroup;
        }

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