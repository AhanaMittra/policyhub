import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { NotificationService } from './core/services/notification.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html', // use './app.component.html' if that is your file name
  styleUrl: './app.scss',     // use './app.component.scss' if that is your file name
})
export class App {            // keep 'AppComponent' if that is what main.ts imports
  protected readonly notifications = inject(NotificationService);
}