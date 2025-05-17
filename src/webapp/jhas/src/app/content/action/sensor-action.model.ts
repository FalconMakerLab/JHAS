export interface IHeader {
    name: string,
    values: string[]
}

export enum RequestType {
    GET = 'GET',
    POST = 'POST',
    PUT = 'PUT',
    DELETE = 'DELETE'
}

export interface IAction {
    id?: string,
    sensorName?: string,
    action?: string,
    query?: string,
    headers?: IHeader[],
    requestType?: RequestType
}