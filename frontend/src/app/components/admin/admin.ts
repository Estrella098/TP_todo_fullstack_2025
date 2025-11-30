import { Component, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DragDropModule, CdkDragDrop, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { Todo } from '../../models/todo.model';
import { UserWithTasks } from '../../models/user.model';
import { TodoService } from '../../services/todo.service';

 

@Component({
  selector: 'app-admin',
  templateUrl: './admin.html',
  styleUrls: ['./admin.scss'],
  standalone: true,
  imports: [CommonModule, DragDropModule]
})
export class Admin implements OnInit {

  unassignedTasks: Todo[] = [];
  users: UserWithTasks[] = [];
  connectedLists: string[] = [];
  isDark = signal(window.matchMedia('(prefers-color-scheme: dark)').matches);

  constructor(private todoService: TodoService) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData() {
    this.todoService.getUnassigned().subscribe({
      next: (tasks) => {
        this.unassignedTasks = tasks;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des tâches non assignées:', error);
      }
    });

    this.todoService.getUsersWithTasks().subscribe({
      next: (users) => {
        this.users = users;
        this.connectedLists = [
          'unassigned',
          ...users.map(u => 'user-' + u.id)
        ];
      },
      error: (error) => {
        console.error('Erreur lors du chargement des utilisateurs:', error);
      }
    });
  }

  drop(event: CdkDragDrop<Todo[]>, targetUser?: UserWithTasks) {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
      return;
    }

    const task = event.previousContainer.data[event.previousIndex];
    if (!task?.id) {
      console.error('Tâche invalide');
      return;
    }

    const previousData = [...event.previousContainer.data];
    const currentData = [...event.container.data];

    transferArrayItem(
      event.previousContainer.data,
      event.container.data,
      event.previousIndex,
      event.currentIndex
    );

    const apiCall = targetUser 
      ? this.todoService.assignTask(task.id, targetUser.id)
      : this.todoService.unassignTask(task.id);

    apiCall.subscribe({
      error: (error) => {
        console.error('Erreur lors de la mise à jour de la tâche:', error);
        event.previousContainer.data = previousData;
        event.container.data = currentData;
      }
    });
  }

  createTask(title: string) {
    if (!title.trim()) return;

    const newTask: Todo = { 
      title: title.trim(), 
      completed: false 
    };

    this.todoService.addTodo(newTask).subscribe({
      next: () => {
        this.loadData(); 
      },
      error: (error) => {
        console.error('Erreur lors de la création de la tâche:', error);
      }
    });
  }

  toggleTheme() {
    this.isDark.set(!this.isDark());
  }
}