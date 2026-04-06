import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'relativeTime',
  standalone: true,
  pure: true
})
export class RelativeTimePipe implements PipeTransform {
  transform(value: Date | string | undefined | null): string {
    if (!value) return 'Never';
    const diffMs = Date.now() - new Date(value).getTime();
    if (diffMs < 0) return 'Just now';
    if (diffMs < 60_000) return 'Just now';
    if (diffMs < 3_600_000) return `${Math.floor(diffMs / 60_000)}m ago`;
    if (diffMs < 86_400_000) return `${Math.floor(diffMs / 3_600_000)}h ago`;
    if (diffMs < 2_592_000_000) return `${Math.floor(diffMs / 86_400_000)}d ago`;
    return new Date(value).toLocaleDateString();
  }
}
