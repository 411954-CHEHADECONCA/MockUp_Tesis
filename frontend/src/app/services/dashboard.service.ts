import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private apiUrl = 'http://localhost:8080/api/dashboard';

  constructor(private http: HttpClient) {}

  getMetrics(currency: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/metrics`, { params: { currency } });
  }

  getCashFlowChart(currency: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/charts/cashflow`, { params: { currency } });
  }

  getInvestmentsChart(currency: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/charts/investments`, { params: { currency } });
  }

  getCardDebtChart(currency: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/charts/card-debt`, { params: { currency } });
  }

  getPerformanceChart(currency: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/charts/performance`, { params: { currency } });
  }
}
