import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';
import { Todo } from '../models/todo.model';
import { UserWithTasks } from '../models/user.model';

@Injectable({
  providedIn: 'root',
})
export class TodoService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/todos';

  getTodos(): Observable<Todo[]> {
    return this.http.get<Todo[]>(this.apiUrl).pipe(
      catchError(this.handleError)
    );
  }

  addTodo(todo: Todo): Observable<Todo> {
    return this.http.post<Todo>(this.apiUrl, todo).pipe(
      catchError(this.handleError)
    );
  }

  updateTodo(todo: Todo): Observable<Todo> {
    return this.http.put<Todo>(`${this.apiUrl}/${todo.id}`, todo).pipe(
      catchError(this.handleError)
    );
  }

  deleteTodo(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      catchError(this.handleError)
    );
  }

  getUnassigned(): Observable<Todo[]> {
    return this.http.get<Todo[]>(`${this.apiUrl}/unassigned`).pipe(
      catchError(this.handleError)
    );
  }

  getUsersWithTasks(): Observable<UserWithTasks[]> {
    return this.http.get<UserWithTasks[]>(`${this.apiUrl}/users`).pipe(
      catchError(this.handleError)
    );
  }

  assignTask(taskId: number, userId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/${taskId}/assign/${userId}`, {}).pipe(
      catchError(this.handleError)
    );
  }

  unassignTask(taskId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/${taskId}/unassign`, {}).pipe(
      catchError(this.handleError)
    );
  }

  private handleError(error: any) {
    console.error('Une erreur est survenue:', error);
    return throwError(() => new Error('Erreur lors de l\'opération'));
  }
}