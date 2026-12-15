import { Injectable } from '@angular/core';

declare global {
  interface Window {
    umami?: { track: (nome: string, dados?: Record<string, unknown>) => void };
  }
}

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  evento(nome: string, dados?: Record<string, unknown>): void {
    try {
      window.umami?.track(nome, dados);
    } catch {
      // Catch vazio para nao retornar erros e nao quebrar a aplicação
    }
  }
}