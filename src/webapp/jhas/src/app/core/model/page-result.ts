export interface IPage {
    content?: any[],
    pageable?: {
        pageNumber?: number,
        pageSize?: number
    },
    totalPages?: number,
    totalElements?: number
}