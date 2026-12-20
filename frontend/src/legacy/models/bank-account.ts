export type AccountType = 'CURRENT' | 'SAVINGS';

export interface BankAccount {
  id: string;
  balance: number;
  type: AccountType;
  currency: string;
  createdAt: string;
  customerId: number;
}

export interface NewBankAccount {
  balance: number;
  type: AccountType;
  currency: string;
  customerId: number;
}
