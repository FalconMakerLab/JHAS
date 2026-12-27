import {JsonValue, Reading} from './action-response.model';

function scalar(value: JsonValue): string {
  return value === '' ? '""' : String(value);
}

function namedReading(item: JsonValue): Reading | undefined {
  if (!item || typeof item !== 'object' || Array.isArray(item)) return;
  const {name, value, unit, uom} = item;
  if (typeof name !== 'string' || !name || value === undefined) return;
  if (value !== null && typeof value === 'object') return;
  if (Object.keys(item).some(key => !['name', 'value', 'unit', 'uom'].includes(key))) return;
  const suffix = unit ?? uom ?? '';
  if (typeof suffix !== 'string') return;
  return {label: name, value: scalar(value) + (suffix ? ' ' + suffix : '')};
}

export function parseReadings(body: JsonValue): Reading[] {
  const readings: Reading[] = [];

  function visit(value: JsonValue, path: string, topLevelItem = false): void {
    if (value === null || typeof value !== 'object') {
      readings.push({label: path || 'Value', value: scalar(value)});
      return;
    }

    const named = namedReading(value);
    if (named) {
      readings.push(path && !topLevelItem ? {...named, label: path + '.' + named.label} : named);
    } else if (Object.keys(value).length === 0) {
      readings.push({label: path || 'Value', value: JSON.stringify(value)});
    } else if (Array.isArray(value)) {
      value.forEach((item, index) => visit(item, path + '[' + index + ']', !path));
    } else {
      for (const [key, item] of Object.entries(value)) {
        const label = key || '""';
        visit(item, path ? path + '.' + label : label);
      }
    }
  }

  visit(body, '');
  return readings;
}

function shorten(text: string): string {
  return text.length > 50 ? text.slice(0, 49) + '…' : text;
}

export function previewReadings(body: JsonValue, readings: Reading[]) {
  const nested = body !== null && typeof body === 'object' &&
    Object.values(body).some(item => item !== null && typeof item === 'object' && !namedReading(item));
  if (nested) {
    return {rows: [{label: 'JSON', value: shorten(JSON.stringify(body))}], more: 0};
  }

  const rows = readings.slice(0, 3).map(row => ({label: shorten(row.label), value: shorten(row.value)}));
  return {rows, more: readings.length - rows.length};
}
