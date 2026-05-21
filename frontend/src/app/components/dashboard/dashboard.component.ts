import { Component, effect, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgApexchartsModule } from 'ng-apexcharts';
import { DashboardService } from '../../services/dashboard.service';
import { StateService } from '../../services/state.service';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, NgApexchartsModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  // KPIs
  public metrics = signal<{
    netEquity: number;
    monthlyCashFlow: number;
    nextCardPayment: number;
    realReturnVsBenchmark: number;
  }>({
    netEquity: 0,
    monthlyCashFlow: 0,
    nextCardPayment: 0,
    realReturnVsBenchmark: 0
  });

  public loading = signal<boolean>(true);

  // Configuración de Gráficos (ApexCharts)
  // 1. Gráfico de Evolución Patrimonial
  public performanceChartOptions: any = {};
  // 2. Gráfico de Flujo de Caja
  public cashFlowChartOptions: any = {};
  // 3. Gráfico de Asignación de Portafolio
  public allocationChartOptions: any = {};
  // 4. Gráfico de Deuda en Tarjeta Proyectada
  public cardDebtChartOptions: any = {};

  constructor(
    private dashboardService: DashboardService,
    public stateService: StateService
  ) {
    // Angular Signals Effect: Recarga los datos automáticamente cuando cambia la moneda activa
    effect(() => {
      const currency = this.stateService.activeCurrency();
      this.loadDashboardData(currency);
    });
  }

  ngOnInit(): void {
    // El effect cargará inicialmente los datos
  }

  private loadDashboardData(currency: 'ARS' | 'USD'): void {
    this.loading.set(true);

    // Ejecutamos las llamadas HTTP en paralelo
    forkJoin({
      metrics: this.dashboardService.getMetrics(currency),
      cashFlow: this.dashboardService.getCashFlowChart(currency),
      investments: this.dashboardService.getInvestmentsChart(currency),
      cardDebt: this.dashboardService.getCardDebtChart(currency),
      performance: this.dashboardService.getPerformanceChart(currency)
    }).subscribe({
      next: (res) => {
        this.metrics.set(res.metrics);
        this.setupPerformanceChart(res.performance, currency);
        this.setupCashFlowChart(res.cashFlow, currency);
        this.setupAllocationChart(res.investments);
        this.setupCardDebtChart(res.cardDebt, currency);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Error al cargar datos del dashboard:', err);
        this.loading.set(false);
      }
    });
  }

  // Inicialización de Gráfico 1: Evolución Patrimonial vs IPC vs MEP
  private setupPerformanceChart(data: any, currency: string): void {
    this.performanceChartOptions = {
      series: [
        {
          name: 'Patrimonio Neto',
          data: data.equity
        },
        {
          name: 'Índice de Inflación (IPC)',
          data: data.ipc
        },
        {
          name: 'Devaluación (Dólar MEP)',
          data: data.mep
        }
      ],
      chart: {
        type: 'line',
        height: 350,
        toolbar: { show: false },
        background: 'transparent'
      },
      theme: { mode: 'dark' },
      colors: ['#6366f1', '#f59e0b', '#10b981'], // Indigo, Ambar, Esmeralda
      stroke: {
        width: [4, 2, 2],
        curve: 'smooth',
        dashArray: [0, 5, 5] // Líneas punteadas para inflación y MEP
      },
      xaxis: {
        categories: data.categories,
        labels: { style: { colors: '#94a3b8' } }
      },
      yaxis: {
        labels: {
          style: { colors: '#94a3b8' },
          formatter: (value: number) => this.formatCurrency(value, currency, true)
        }
      },
      tooltip: {
        y: {
          formatter: (value: number) => this.formatCurrency(value, currency)
        }
      },
      grid: {
        borderColor: '#334155',
        strokeDashArray: 4
      },
      legend: {
        labels: { colors: '#f8fafc' },
        position: 'top'
      }
    };
  }

  // Inicialización de Gráfico 2: Ingresos vs Egresos (Barras agrupadas)
  private setupCashFlowChart(data: any, currency: string): void {
    this.cashFlowChartOptions = {
      series: [
        {
          name: 'Ingresos',
          data: data.incomes
        },
        {
          name: 'Gastos',
          data: data.expenses
        }
      ],
      chart: {
        type: 'bar',
        height: 350,
        toolbar: { show: false },
        background: 'transparent'
      },
      theme: { mode: 'dark' },
      colors: ['#10b981', '#ef4444'], // Esmeralda para ingresos, rojo para gastos
      plotOptions: {
        bar: {
          horizontal: false,
          columnWidth: '55%',
          borderRadius: 4
        }
      },
      dataLabels: { enabled: false },
      stroke: {
        show: true,
        width: 2,
        colors: ['transparent']
      },
      xaxis: {
        categories: data.categories,
        labels: { style: { colors: '#94a3b8' } }
      },
      yaxis: {
        labels: {
          style: { colors: '#94a3b8' },
          formatter: (value: number) => this.formatCurrency(value, currency, true)
        }
      },
      tooltip: {
        y: {
          formatter: (value: number) => this.formatCurrency(value, currency)
        }
      },
      grid: {
        borderColor: '#334155',
        strokeDashArray: 4
      },
      legend: {
        labels: { colors: '#f8fafc' },
        position: 'top'
      }
    };
  }

  // Inicialización de Gráfico 3: Diversificación de Portafolio (Dona)
  private setupAllocationChart(data: any): void {
    this.allocationChartOptions = {
      series: data.series,
      chart: {
        type: 'donut',
        height: 350,
        background: 'transparent'
      },
      theme: { mode: 'dark' },
      labels: data.labels.map((label: string) => {
        // Formatear etiquetas de tipos de inversión para mejor lectura
        if (label === 'EFECTIVO') return 'Efectivo';
        if (label === 'BONO') return 'Bonos Renta Fija';
        if (label === 'LETRA') return 'Letras del Tesoro';
        if (label === 'FCI') return 'Fondos Comunes (FCI)';
        return label;
      }),
      colors: ['#3b82f6', '#8b5cf6', '#ec4899', '#f59e0b'], // Azul, Violeta, Rosa, Ambar
      responsive: [
        {
          breakpoint: 480,
          options: {
            chart: { width: 200 },
            legend: { position: 'bottom' }
          }
        }
      ],
      legend: {
        position: 'bottom',
        labels: { colors: '#f8fafc' }
      },
      stroke: { colors: ['#1e293b'] } // Borde gris oscuro para integrarse al card
    };
  }

  // Inicialización de Gráfico 4: Proyección de Deuda en Cuotas (Barras)
  private setupCardDebtChart(data: any, currency: string): void {
    this.cardDebtChartOptions = {
      series: [
        {
          name: 'Deuda Diferida Proyectada',
          data: data.series
        }
      ],
      chart: {
        type: 'bar',
        height: 350,
        toolbar: { show: false },
        background: 'transparent'
      },
      theme: { mode: 'dark' },
      colors: ['#ef4444'], // Rojo/Coral para deudas
      plotOptions: {
        bar: {
          horizontal: false,
          columnWidth: '60%',
          borderRadius: 4
        }
      },
      dataLabels: { enabled: false },
      xaxis: {
        categories: data.categories,
        labels: { style: { colors: '#94a3b8' } }
      },
      yaxis: {
        labels: {
          style: { colors: '#94a3b8' },
          formatter: (value: number) => this.formatCurrency(value, currency, true)
        }
      },
      tooltip: {
        y: {
          formatter: (value: number) => this.formatCurrency(value, currency)
        }
      },
      grid: {
        borderColor: '#334155',
        strokeDashArray: 4
      }
    };
  }

  // Utilidad de formateo de moneda para la interfaz
  public formatCurrency(value: number, currency: string, isCompact = false): string {
    const symbol = currency === 'ARS' ? '$' : 'US$';
    if (isCompact && value >= 1000000) {
      return `${symbol} ${(value / 1000000).toFixed(1)}M`;
    }
    if (isCompact && value >= 1000) {
      return `${symbol} ${(value / 1000).toFixed(0)}k`;
    }
    return `${symbol} ${value.toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
  }
}
