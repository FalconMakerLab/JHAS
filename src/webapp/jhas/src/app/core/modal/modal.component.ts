import { CommonModule } from "@angular/common";
import { Component, ElementRef, EventEmitter, Input, Output } from "@angular/core";
import { FormGroup, ReactiveFormsModule } from "@angular/forms";

@Component({
    selector: 'modal',
    standalone: true,
    templateUrl: './modal.component.html',
    styleUrl: './modal.component.scss',
    imports: [CommonModule, ReactiveFormsModule]
})
export class ModalComponent {
    @Input() size? = 'md';
    @Input() title? = '';
    @Input() showSubmit? = true;
    @Input() customFormGroup?: FormGroup;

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

    onSubmiForm(): void {
        debugger;
        if (this.customFormGroup?.valid) {
          console.log(this.customFormGroup.value);
        } else {
          console.log('Form is invalid');
        }
      }
}