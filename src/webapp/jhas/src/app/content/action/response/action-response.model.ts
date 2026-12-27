export type JsonValue = null | boolean | number | string | JsonValue[] | {[key: string]: JsonValue};

export interface Reading {
  label: string;
  value: string;
}

export interface ActionResponse {
  title: string;
  error: boolean;
  body: JsonValue;
  readings: Reading[];
}
