import { Todo } from './todo.model';

export interface UserWithTasks {
  id: number;
  username: string;
  role: string;
  tasks: Todo[];
}