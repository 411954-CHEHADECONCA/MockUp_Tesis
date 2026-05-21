import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CommonModule } from '@angular/common';
import { StateService } from './services/state.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'Plataforma Finanzas Corporativas';

  constructor(public stateService: StateService) {}

  toggleCurrency(currency: 'ARS' | 'USD') {
    this.stateService.setCurrency(currency);
  }
}
