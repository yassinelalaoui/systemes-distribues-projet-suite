import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Customer } from '../models/customer';
import { EbankApiService } from '../services/ebank-api.service';

@Component({ selector: 'app-customers-page', standalone: true, imports: [CommonModule, FormsModule], templateUrl: './customers.page.html' })
export class CustomersPage implements OnInit {
  private readonly api = inject(EbankApiService);
  customers: Customer[] = [];
  loading = true;
  error = '';
  notice = '';
  name = '';
  email = '';

  ngOnInit(): void { this.refresh(); }

  refresh(): void {
    this.loading = true;
    this.api.customers().subscribe({
      next: rows => { this.customers = rows; this.loading = false; this.error = ''; },
      error: () => { this.loading = false; this.error = 'Les clients sont inaccessibles. Vérifiez que Customer Service et la Gateway sont démarrés.'; },
    });
  }

  create(): void {
    this.api.createCustomer({ name: this.name.trim(), email: this.email.trim() }).subscribe({
      next: customer => { this.notice = `Le client ${customer.name} a été créé.`; this.name = ''; this.email = ''; this.refresh(); },
      error: () => { this.error = 'La création du client a échoué.'; },
    });
  }
}
