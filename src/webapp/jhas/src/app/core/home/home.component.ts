import {Component, computed, OnInit, signal} from "@angular/core";
import {Router, RouterLink} from "@angular/router";
import {CommonModule} from "@angular/common";
import {HttpResponse} from "@angular/common/http";
import {SensorService} from "../../content/sensor/sensor.service";
import {ActionExecutionService} from "../../content/action/action-execution.service";
import {LastResponseComponent} from "../../content/action/response/last-response.component";
import {ISensor} from "../../content/sensor/sensor.model";
import {IAction} from "../../content/action/sensor-action.model";
import {RelativeTimePipe} from "../utils/relative-time.pipe";
import {StatusDotComponent} from "../status-dot/status-dot.component";

@Component({
    selector: 'app-home',
    standalone: true,
    imports: [RouterLink, CommonModule, RelativeTimePipe, StatusDotComponent, LastResponseComponent],
    templateUrl: './home.component.html',
    styleUrl: './home.component.scss'
})
export class HomeComponent implements OnInit {

    private readonly _sensors = signal<ISensor[]>([]);
    readonly lastRefreshed = signal<Date>(new Date());

    readonly totalCount = computed(() => this._sensors().length);
    readonly onlineCount = computed(() => this._sensors().filter(s => this.isOnline(s)).length);
    readonly offlineCount = computed(() => this.totalCount() - this.onlineCount());

    readonly quickActions = computed(() =>
        this._sensors()
            .filter(s => s.sensorType === 'ACTION')
            .flatMap(s => s.sensorActions ?? [])
            .slice(0, 8)
    );

    readonly recentSensors = computed(() =>
        [...this._sensors()]
            .filter(s => s.sensorType === 'READ' || !s.sensorType)
            .sort((a, b) => new Date(b.lastSeen ?? 0).getTime() - new Date(a.lastSeen ?? 0).getTime())
            .slice(0, 10)
    );

    constructor(
        private sensorService: SensorService,
        private execution: ActionExecutionService,
        private router: Router
    ) {}

    ngOnInit(): void {
        this.loadSensors();
    }

    loadSensors(): void {
        this.sensorService.getSensors({ page: 0, size: 100 })
            .subscribe((res: HttpResponse<ISensor[]>) => {
                this._sensors.set(res.body ?? []);
                this.lastRefreshed.set(new Date());
            });
    }

    isOnline(sensor: ISensor): boolean {
        if (!sensor.lastSeen) return false;
        const diffMs = Date.now() - new Date(sensor.lastSeen).getTime();
        return diffMs < 5 * 60 * 1000;
    }

    executeAction(action: IAction): void {
        this.execution.execute(action);
    }

    goToSensor(sensor: ISensor): void {
        this.router.navigate(['/data', sensor.name]);
    }
}
