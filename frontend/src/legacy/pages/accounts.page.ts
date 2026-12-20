import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EbankApiService } from '../services/ebank-api.service';
import { AccountType, BankAccount } from '../models/bank-account';

@Component({ selector: 'app-accounts-page', standalone: true, imports: [CommonModule, FormsModule], templateUrl: './accounts.page.html' })
export class AccountsPage implements OnInit {
  private readonly api = inject(EbankApiService);
  accounts: BankAccount[] = [];
  loading = true;
  error = '';
  notice = '';
  balance = 1500;
  customerId = 1;
  type: AccountType = 'CURRENT';

  ngOnInit(): void { this.refresh(); }

  refresh(): void {
    this.loading = true;
    this.api.accounts().subscribe({
      next: rows => { this.accounts = rows; this.loading = false; this.error = ''; },
      error: () => { this.loading = false; this.error = 'Les comptes sont inaccessibles. Vérifiez que Discovery, Customer, EBank et la Gateway sont démarrés.'; },
    });
  }

  create(): void {
    this.notice = '';
    this.api.createAccount({ balance: Number(this.balance), customerId: Number(this.customerId), type: this.type, currency: 'MAD' }).subscribe({
      next: account => { this.notice = `Le compte #${account.id} a été créé.`; this.refresh(); },
      error: () => { this.error = 'Création refusée. Vérifiez que le client indiqué existe.'; },
    });
  }
}
