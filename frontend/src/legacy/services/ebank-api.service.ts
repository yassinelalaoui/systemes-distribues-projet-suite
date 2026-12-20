import { HttpClient, HttpEvent } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { BankAccount, NewBankAccount } from '../models/bank-account';
import { Customer, NewCustomer } from '../models/customer';

@Injectable({ providedIn: 'root' })
export class EbankApiService {
  private readonly http = inject(HttpClient);
  private readonly gateway = 'http://localhost:9999';

  customers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${this.gateway}/customer-service/customers`);
  }

  createCustomer(customer: NewCustomer): Observable<Customer> {
    return this.http.post<Customer>(`${this.gateway}/customer-service/customers`, customer);
  }

  accounts(): Observable<BankAccount[]> {
    return this.http.get<BankAccount[]>(`${this.gateway}/ebank-service/accounts`);
  }

  createAccount(account: NewBankAccount): Observable<BankAccount> {
    return this.http.post<BankAccount>(`${this.gateway}/ebank-service/accounts`, account);
  }

  ask(query: string, conversationId: string): Observable<string> {
    return this.http.get(`${this.gateway}/ebankbot/chat`, {
      params: { query, conversationId },
      responseType: 'text',
    });
  }

  askStreaming(query: string, conversationId: string): Observable<HttpEvent<string>> {
    return this.http.get(`${this.gateway}/ebankbot/chat/stream`, {
      params: { query, conversationId },
      observe: 'events',
      reportProgress: true,
      responseType: 'text',
    });
  }
}
