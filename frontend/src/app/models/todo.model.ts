export interface Todo {
    id?: number;
    title: string;
    completed: boolean;
    assignedUserId?: number | null;
    assignedUsername?: string | null;
}