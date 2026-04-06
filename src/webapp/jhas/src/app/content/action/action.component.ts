import {Component, computed, OnInit, signal, TemplateRef, ViewChild} from '@angular/core';
import {Router, RouterLink} from '@angular/router';
import {CommonModule} from '@angular/common';
import {HttpResponse} from '@angular/common/http';
import {SensorActionService} from './sensor-action.service';
import {SensorService} from '../sensor/sensor.service';
import {ModalService} from '../../core/modal/modal.service';
import {IAction} from './sensor-action.model';
import {ISensor} from '../sensor/sensor.model';
import {MethodBadgeComponent} from '../../core/method-badge/method-badge.component';

@Component({
  selector: 'app-action',
  standalone: true,
  imports: [RouterLink, CommonModule, MethodBadgeComponent],
  templateUrl: './action.component.html',
  styleUrl: './action.component.scss',
  providers: [ModalService]
})
export class ActionComponent implements OnInit {
  @ViewChild('deleteConfirmTemplate') deleteConfirmTemplate!: TemplateRef<any>;
  @ViewChild('runResponseTemplate') runResponseTemplate!: TemplateRef<any>;

  private readonly _actions = signal<IAction[]>([]);
  private readonly _sensors = signal<ISensor[]>([]);
  readonly searchTerm = signal('');
  isLoading = false;

  readonly filteredActions = computed(() => {
    const term = this.searchTerm().toLowerCase().trim();
    return term
      ? this._actions().filter(a =>
          a.sensorName.toLowerCase().includes(term) ||
          (a.action ?? '').toLowerCase().includes(term)
        )
      : this._actions();
  });

  readonly groupedActions = computed(() => {
    const groups = new Map<string, IAction[]>();
    for (const action of this.filteredActions()) {
      const key = action.sensorName;
      if (!groups.has(key)) groups.set(key, []);
      groups.get(key)!.push(action);
    }
    return Array.from(groups.entries()).map(([sensorName, actions]) => ({ sensorName, actions }));
  });

  readonly sensorNames = computed(() => this._sensors().map(s => s.name));

  constructor(
    private actionService: SensorActionService,
    private sensorService: SensorService,
    private modalService: ModalService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.isLoading = true;
    this.sensorService.getSensors({ page: 0, size: 100 })
      .subscribe((res: HttpResponse<ISensor[]>) => {
        const sensors = res.body ?? [];
        this._sensors.set(sensors);
        const allActions = sensors.flatMap(s => s.sensorActions ?? []);
        this._actions.set(allActions);
        this.isLoading = false;
      });
  }

  runAction(action: IAction): void {
    this.actionService.executeAction(action.id)
      .subscribe({
        next: (res: HttpResponse<any>) => {
          this.modalService.open(this.runResponseTemplate, {
            size: 'md', title: 'Response', showSubmit: false,
            context: { response: res.body }
          });
        },
        error: (err: any) => {
          this.modalService.open(this.runResponseTemplate, {
            size: 'md', title: 'Error', showSubmit: false,
            context: { response: err }
          });
        }
      });
  }

  editAction(action: IAction): void {
    this.router.navigate(['/action-form/edit', action.id], { state: { action } });
  }

  confirmDelete(action: IAction): void {
    this.modalService.open(this.deleteConfirmTemplate, {
      size: 'md', title: 'Delete Action', showSubmit: true,
      context: { action }
    }).subscribe(result => {
      if (result === 'confirm') {
        this.actionService.deleteAction(action.id)
          .subscribe(() => this.loadAll());
      }
    });
  }
}
