import { Injectable, signal } from '@angular/core';

/** Very small toast service: shows one message for 4 seconds. */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  readonly message = signal<string | null>(null);
  private timer?: ReturnType<typeof setTimeout>;

  show(message: string): void {
    this.message.set(message);
    clearTimeout(this.timer);
    this.timer = setTimeout(() => this.message.set(null), 4000);
  }

  clear(): void {
    this.message.set(null);
  }
}