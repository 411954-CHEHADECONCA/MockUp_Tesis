import { Injectable, signal } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class StateService {
  // Signal para almacenar la moneda seleccionada de manera reactiva y compartida
  public activeCurrency = signal<'ARS' | 'USD'>('ARS');

  setCurrency(currency: 'ARS' | 'USD') {
    this.activeCurrency.set(currency);
  }
}
