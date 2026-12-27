import {parseReadings, previewReadings} from './action-response-parser';
import {JsonValue} from './action-response.model';

describe('Action response parser', () => {
  it('displays independent switch states and single fields', () => {
    expect(parseReadings({SWITCH_ONE: 'ENABLED', SWITCH_TWO: 'DISABLED'})).toEqual([
      {label: 'SWITCH_ONE', value: 'ENABLED'}, {label: 'SWITCH_TWO', value: 'DISABLED'}
    ]);
    expect(parseReadings({value: 1})).toEqual([{label: 'value', value: '1'}]);
  });

  it('recognizes named readings and only uses supplied units', () => {
    const body: JsonValue = [{name: 'temperature', value: 0, unit: '°C'}, {name: 'humidity', value: 61}];
    const readings = parseReadings(body);
    expect(readings).toEqual([{label: 'temperature', value: '0 °C'}, {label: 'humidity', value: '61'}]);
    expect(previewReadings(body, readings)).toEqual({rows: readings, more: 0});
  });

  it('retains the paths of nested readings and shortens complex previews', () => {
    const body: JsonValue = [{room: {temperature: 20, humidity: 50}}, {room: {temperature: 22}}];
    const readings = parseReadings(body);
    expect(readings).toEqual([
      {label: '[0].room.temperature', value: '20'},
      {label: '[0].room.humidity', value: '50'},
      {label: '[1].room.temperature', value: '22'}
    ]);
    expect(previewReadings(body, readings).rows).toEqual([
      {label: 'JSON', value: JSON.stringify(body).slice(0, 49) + '…'}
    ]);
  });

  it('distinguishes scalar values and empty containers', () => {
    expect(parseReadings([0, false, null, '', [], {}]).map(r => r.value))
      .toEqual(['0', 'false', 'null', '""', '[]', '{}']);
    expect(parseReadings('ENABLED')).toEqual([{label: 'Value', value: 'ENABLED'}]);
    expect(parseReadings(null)).toEqual([{label: 'Value', value: 'null'}]);
  });

  it('limits the preview to three entries without truncating the full response', () => {
    const body = {a: 'x'.repeat(100), b: 0, c: null, d: false};
    const readings = parseReadings(body);
    const preview = previewReadings(body, readings);
    expect(preview.rows.length).toBe(3);
    expect(preview.rows[0].value.length).toBe(50);
    expect(preview.more).toBe(1);
    expect(readings[0].value).toBe(body.a);
    expect(readings.length).toBe(4);
  });
});
