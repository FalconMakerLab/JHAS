const temperature = new Intl.NumberFormat('pl-PL', {
  minimumFractionDigits: 1, maximumFractionDigits: 20
});
const number = new Intl.NumberFormat('pl-PL', {maximumFractionDigits: 20});
const date = new Intl.DateTimeFormat('pl-PL', {
  timeZone: 'Europe/Warsaw', day: 'numeric', month: 'long', year: 'numeric'
});
const time = new Intl.DateTimeFormat('pl-PL', {
  timeZone: 'Europe/Warsaw', hour: '2-digit', minute: '2-digit'
});

export function displayUnit(unit?: string): string {
  return unit === 'C' ? '°C' : unit ?? '';
}

export function displayValue(value: number, unit?: string): string {
  return (displayUnit(unit) === '°C' ? temperature : number).format(value);
}

export function readingDateLabel(iso: string): string {
  const instant = new Date(iso);
  return `${date.format(instant)}, godz. ${time.format(instant)}`;
}
