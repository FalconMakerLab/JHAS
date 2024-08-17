import { Component, ElementRef, EventEmitter, Input, Output } from "@angular/core";

@Component({
    selector: 'modal',
    standalone: true,
    templateUrl: './modal.component.html',
    styleUrl: './modal.component.scss'
})
export class ModalComponent {
    @Input() size? = 'md';
    @Input() title? = '';

    @Output() closeEvent = new EventEmitter();
    @Output() submitEvent = new EventEmitter();

    constructor(private elementRef: ElementRef) {

    }

    close(): void {
        this.elementRef.nativeElement.remove();
        this.closeEvent.emit();
    }

    submit(): void {
        this.elementRef.nativeElement.remove();
        this.submitEvent.emit();
    }
}